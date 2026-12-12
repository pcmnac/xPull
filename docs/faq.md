# FAQ and limitations

**How fast is it?** Close to the loop it replaces, because the parser is where the time goes. JMH on a feed of 1,000 items
(`benchmarks/`, JDK 21, kxml2, a modest 4-core machine, so read the ratios, not the absolutes):

| | 10 items | 1,000 items |
|---|---|---|
| parser alone, no extraction | 46 µs | 1,248 µs |
| hand-written loop | 44 µs | 1,274 µs |
| xPull | 51 µs | 1,613 µs |

xPull cost about 25% more than the hand-written loop here, for reading each item with a nested `XPull.parse` (declaration matching,
a `Result` per item). If that matters for a hot path, read the items with a plain `TagParser` instead of a nested parse. Run
`benchmarks/` yourself before deciding.

**Is it thread-safe?** Tags are immutable, so declared tags can be shared by any number of threads, and `XPull` keeps no state between
calls. A *parser* is not thread-safe: use one per document and thread. A `TagParser` you write is as thread-safe as what it touches.

**How much memory does it use?** Only what the parser holds plus the values you keep. Nothing of the document is retained by xPull.
A `TagParser` that returns `null` (see [Recipes](recipes.md#big-documents-without-keeping-the-items)) keeps nothing at all.

**Why does a tag not match?** Only direct children are matched. If the element is nested, give a path (`"servers/server"`); if the
parser is namespace-aware and the tag has `inNamespace`, the URI must be the same. With `Order.SEQUENCE`, a tag that comes before an
already matched one is no longer searched.

**What if an element appears twice?** For a single tag, the last occurrence wins (`Order.ANY`); for a list, all are collected.

**Can I read attributes of the element a tag matched?** Yes, inside its `TagParser`, before reading the content: see `Attributes`.
Attributes of the element passed to `XPull.parse` itself are read by you, before the call, with `Attributes`.

**Can I stop early?** Not with the declarative API: `XPull.parse` reads the element to its end. Use the raw parser, or a `TagParser`
that does its own work, when you need to stop after the first match.

**Does it write XML?** No.

**Does it support schemas, XPath, DOM?** No (see [Comparison](comparison.md)).

**Does it work with StAX?** Not directly: it needs an `XmlPullParser`. On the JVM use kxml2 (or another implementation).

## Limitations

- Direct-child paths only: no predicates, wildcards or `//`.
- Mixed content (text interleaved with elements) is not supported by `Tag.text`: `nextText()` fails on an element with children.
- Entities defined in a DOCTYPE are not resolved ([Security](security.md)); the five built-in ones and numeric references are.
- `Tag.date` uses `SimpleDateFormat` patterns, so it returns `java.util.Date`; use `localDate` or `instant` for `java.time`.

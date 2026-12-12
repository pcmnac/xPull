# Migrating from the 0.1 API to 0.2

0.1 was never released to Maven Central; it lived in this repository since 2013 (an Android project, package `com.google.code.xpull`).
0.2 is a redesign of the API, with new coordinates and a new package.

| 0.1 | 0.2 |
| --- | --- |
| `com.github.pcmnac:xpull` (not published) | `io.github.pcmnac:xpull` |
| package `com.google.code.xpull` | package `io.github.pcmnac.xpull` (`SafeParsers` moved from `.util` to the root package) |
| `new StringTag("name", true)` | `Tag.text("name").required()` |
| `new IntTag("age")`, `LongTag`, `BooleanTag`, `DateTag` | `Tag.integer("age")`, `Tag.longValue`, `Tag.bool`, `Tag.date` |
| `new ListTag<>(new Tag<>("item", parser))` | `Tag.list(Tag.of("item", parser))` |
| `tag.val()` after `XPull.parse(parser, new Tag<?>[] {...})` | `Result r = XPull.parse(parser, tag, ...)`, then `r.get(tag)` |
| `BaseTagParser<T>` subclasses, `ITagParser<T>` | a lambda or method reference as `TagParser<T>` |
| `ITagHandler` callbacks | use the value from `Result`, or do it in your `TagParser` |
| `RuntimeException("Missing required tag: x")` | `XPullException` (an `XmlPullParserException`) with line and column |
| `NumberFormatException`, `RuntimeException(ParseException)` | `XPullException` whose cause is the original exception |
| `parser.nextTag()` before `XPull.parse` | not needed when the parser has not started |

## Behavior changes

- **Matching is by direct child.** 0.1 matched an element at any depth below the current one, so wrapper elements were transparent
  (`<servers><server>` was found by a `server` tag). Now say it with a path: `Tag.list(Tag.of("servers/server", ...))`.
- **Order.** 0.1 always required the declaration order. The default is now `Order.ANY`; pass `Order.SEQUENCE` for the old rule.
- **Tags are immutable.** They no longer hold the parsed value, so they can be constants shared by threads and documents.
- **Dates are strict.** `2013-02-30` is an error instead of March 2, and parsing does not depend on the default locale.
- **Java 17** instead of 21.

# API reference

Package `io.github.pcmnac.xpull`. The Javadoc is published with the artifact on Maven Central.

## `XPull`

| Method | |
|---|---|
| `Result parse(XmlPullParser parser, Tag<?>... tags)` | Reads the children of the element the parser is on (or of the root, if the parser has not started) in `Order.ANY`. Leaves the parser on that element's end tag. |
| `Result parse(XmlPullParser parser, Order order, Tag<?>... tags)` | The same, with the order chosen. |

Throws `XPullException` (a required tag is missing, a value is invalid, the parser is not on a start tag) and `XmlPullParserException`
(the XML is malformed). Declaring the same tag twice, or a path and its prefix, is an `IllegalArgumentException`.

## `Tag<T>`

Immutable.

| Factory | Value |
|---|---|
| `Tag.of(path, TagParser<T>)` | whatever the parser returns |
| `Tag.text(path)` | the text of the element, as in the document |
| `Tag.integer(path)`, `Tag.longValue(path)` | `Integer`, `Long`; whitespace around is ignored |
| `Tag.bool(path)` | `Boolean`: `true`, `1`, `on` (case-insensitive) are true |
| `Tag.date(path)`, `Tag.date(path, pattern)` | `java.util.Date`, strict, default pattern `yyyy-MM-dd` |
| `Tag.localDate(path)`, `Tag.instant(path)` | ISO-8601 `LocalDate`, `Instant` |
| `Tag.list(Tag<E>)` | `List<E>` with every matching element |

| Method | |
|---|---|
| `required()` | a copy that must be present (for a list, at least one) |
| `inNamespace(uri)` | a copy that matches only this namespace (the last element of a path) |
| `path()`, `namespace()`, `isRequired()`, `isList()` | what was declared |

A `path` is a name or slash-separated names of direct children (`"servers/server"`). Empty segments and surrounding spaces are rejected.

## `TagParser<T>`

`T parse(XmlPullParser parser) throws XmlPullParserException, IOException`. Called with the parser on the start tag; it must leave it on the
matching end tag (`parser.nextText()` and `XPull.parse` do).

## `Result`

| Method | |
|---|---|
| `get(tag)` | the value: never `null` for a required tag, `null` for an absent optional tag, an empty list for an absent list |
| `find(tag)` | the value as an `Optional` |
| `has(tag)` | whether the element was in the document |

## `Order`

`ANY` (default) and `SEQUENCE`, described in [Concepts](concepts.md#order).

## `Attributes`

Static helpers that read the attributes of the element the parser is on: `get`, `require`, `getInt`, `requireInt`, `getLong`,
`getBoolean`. Problems are `XPullException`s.

## `XPullException`

`extends XmlPullParserException`. `getLineNumber()` and `getColumnNumber()` give the position (-1 when unknown); the message ends with it.

## `SafeParsers`

| Method | |
|---|---|
| `newParser(Reader)`, `newParser(InputStream, encoding)` | a parser with DOCTYPE processing and validation off |
| `newParser(Reader, boolean namespaceAware)`, `newParser(InputStream, encoding, boolean)` | the same, with namespace processing on or off |
| `harden(XmlPullParser)` | turns those features off on a parser you made, before `setInput` |

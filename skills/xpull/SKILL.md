---
name: xpull
description: Read XML declaratively with xPull (io.github.pcmnac:xpull) on top of XmlPullParser, on Android or the JVM. Use when a Java project depends on xPull, or when asked to replace hand-written XmlPullParser next()/nextText() loops with tags and a Result.
---

# xPull

Declare the tags you want, call `XPull.parse`, read values from the `Result`. Java 17+, MIT, streaming (flat memory). You supply the
`XmlPullParser` (Android's, or kxml2 on the JVM).

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>xpull</artifactId>
  <version>1.0.0</version>
</dependency>
```

## Model

```java
static final Tag<String> TITLE = Tag.text("title").required();
static final Tag<Integer> PAGES = Tag.integer("pages");
static final Tag<List<String>> TAGS = Tag.list(Tag.text("tag"));

XmlPullParser p = SafeParsers.newParser(new StringReader(xml));
p.nextTag();                                   // positioned on the root element
Result r = XPull.parse(p, TITLE, PAGES, TAGS);
String title = r.get(TITLE);                   // required: present or XPullException
Optional<Integer> pages = r.find(PAGES);
```

## Rules

- Tags are **immutable constants**; values live in the `Result` of one call. Never store state in a tag.
- `XPull.parse` reads the **children of the current element**; position the parser on that element first (`nextTag()`).
- **Direct children only.** Nested data needs a path (`Tag.text("servers/server")`) or a nested `XPull.parse` inside a `TagParser`.
- Unknown elements are skipped. A repeated single tag: last wins; `Tag.list` collects all.
- `Order.SEQUENCE` enforces document order for required tags; the default `Order.ANY` does not.
- A `TagParser` starts on the start tag and **must end on the end tag** (`nextText()` or a nested `XPull.parse`). Read attributes
  first, with `Attributes`.
- Namespaces: `SafeParsers.newParser(reader, true)` plus `tag.inNamespace(uri)` (applies to the last path segment).
- Untrusted XML: use `SafeParsers.newParser`/`harden` (DOCTYPE and validation off). xPull never opens network or files.
- Errors are `XPullException` (an `XmlPullParserException`) with line and column.
- Do not hand-write `next()` loops for what a tag can express; do not add a `//`, wildcard or predicate: they are not supported.

## Docs

https://pcmnac.github.io/xPull/llms-full.txt (everything), https://pcmnac.github.io/xPull/ (site).

# xPull

<p align="center"><img src="docs/images/hero.svg" alt="xPull: declare the tags, get typed values" width="100%"></p>

[![CI](https://github.com/pcmnac/xPull/actions/workflows/ci.yml/badge.svg)](https://github.com/pcmnac/xPull/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.pcmnac/xpull)](https://central.sonatype.com/artifact/io.github.pcmnac/xpull)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/pcmnac/xPull/badge)](https://scorecard.dev/viewer/?uri=github.com/pcmnac/xPull)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18094/badge)](https://www.bestpractices.dev/projects/18094)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Java 17+](https://img.shields.io/badge/java-17%2B-blue.svg)
![Runtime dependencies](https://img.shields.io/badge/runtime%20dependencies-0-brightgreen.svg)

**Declarative XML reading for Java, on top of XmlPullParser.** You declare the tags you expect, mark some as required, and `XPull.parse`
turns the children of an element into typed values, instead of writing the usual `next()` / `getName()` / `nextText()` loop by hand.
It streams, so memory stays flat for big documents. It works wherever an `XmlPullParser` exists: Android (built in) and the JVM
(with [kxml2](https://kxml.sourceforge.net/) or another implementation). Java 17+, no runtime dependency.

> **Status: stable (1.0).** The public API (everything in `io.github.pcmnac.xpull`) follows [Semantic Versioning](https://semver.org/):
> no breaking change before 2.0. It was redesigned for 1.0 (see [the migration notes](docs/migration.md)). It is a small tool, and it is
> not meant to become an object mapper.

## 30 seconds

Declare tags once, as constants. They are immutable, so they are reusable and thread-safe. Values come back in a `Result`.

```java
// The model and its tags: title is required, year is optional.
record Book(String title, int year) {}

static final Tag<String> TITLE = Tag.text("title").required();
static final Tag<Integer> YEAR = Tag.integer("year");

static final Tag<String> NAME = Tag.text("name").required();
static final Tag<List<Book>> BOOKS =
    Tag.list(
        Tag.of(
            "book",
            parser -> {
              Result r = XPull.parse(parser, TITLE, YEAR);
              return new Book(r.get(TITLE), r.get(YEAR) == null ? 0 : r.get(YEAR));
            }));
```

```java
// Reading <library><name>City</name><book>...</book><book>...</book></library>
XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
Result library = XPull.parse(parser, NAME, BOOKS);

String name = library.get(NAME);
List<Book> books = library.get(BOOKS);
```

This is the code of [`ReadmeExampleTest`](src/test/java/io/github/pcmnac/xpull/ReadmeExampleTest.java), which runs in CI.

## What it gives you

- **Typed values.** `Tag.text`, `integer`, `longValue`, `bool`, `date`, `localDate`, `instant`, or your own `TagParser` for nested objects.
- **Required tags and lists.** `.required()`, `Tag.list(...)`; a missing required tag is an `XPullException` that says where (line and column).
- **Order is your choice.** `Order.ANY` (default) matches children in any order; `Order.SEQUENCE` makes the declaration order part of the contract.
- **Paths.** `Tag.text("servers/server/id")` enters the wrappers and skips everything else; only direct children are matched at each step.
- **Attributes.** `Attributes.require(parser, "id")`, `getInt`, `getBoolean`... from inside a tag parser.
- **Namespaces.** `Tag.text("title").inNamespace("http://purl.org/dc/elements/1.1/")` with a namespace-aware parser.
- **Safe by default.** `SafeParsers` creates parsers with DOCTYPE processing off (no XXE); see [Security](#security).
- **One exception to catch.** `XPullException` is an `XmlPullParserException`, so malformed XML and a document that does not fit are handled together.

## Install

On Maven Central:

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>xpull</artifactId>
  <version>1.0.0</version>
</dependency>
```

`xmlpull:xmlpull` (the API jar) is a `provided` dependency: Android supplies it. On a plain JVM add the API and an implementation:

```xml
<dependency><groupId>xmlpull</groupId><artifactId>xmlpull</artifactId><version>1.1.3.4a</version></dependency>
<dependency><groupId>net.sf.kxml</groupId><artifactId>kxml2</artifactId><version>2.3.0</version></dependency>
```

## More samples, as tests

A Maven `settings.xml` and an RSS feed ([`SamplesTest`](src/test/java/io/github/pcmnac/xpull/SamplesTest.java)), attributes
([`AttributesTest`](src/test/java/io/github/pcmnac/xpull/AttributesTest.java)) and every rule below
([`XPullTest`](src/test/java/io/github/pcmnac/xpull/XPullTest.java)).

### Behavior worth knowing (all covered by tests)

- Only the **direct children** of the element are matched, and unknown children are skipped with everything inside them. Use a path
  (`"channel/item"`) to reach deeper.
- With `Order.ANY`, a single tag that appears twice keeps the **last** value; a list collects all of them.
- With `Order.SEQUENCE`, once a tag matched, the tags declared before it are no longer searched, and the search never jumps over a required tag.
- `XPull.parse` starts on the root element when the parser has not started, and leaves the parser on that element's end tag. Elements
  parsed by your `TagParser` must also end on their end tag (`parser.nextText()` and `XPull.parse` do).
- A required tag that is absent: `XPullException("Missing required tag: <path> in <element> (line 3, column 10)")`. A bad number or date:
  an `XPullException` whose cause is the `NumberFormatException` or `ParseException`. Malformed or truncated XML: the parser's `XmlPullParserException`.
- Number, boolean and date values ignore surrounding whitespace. `bool` is true for `true`, `1` and `on` (case-insensitive). Dates are parsed strictly.

## Security

xPull never creates an XML parser unless you ask `SafeParsers` for one; otherwise it reads from the one you pass in, so its hardening is yours to set.
For untrusted XML use `SafeParsers`:

- `SafeParsers.newParser(Reader)` / `newParser(InputStream, encoding)` create a parser with DOCTYPE processing and validation turned off
  (add `true` as the last argument for namespace processing). `SafeParsers.harden(parser)` does the same for a parser you made (for
  example Android's `Xml.newPullParser()`); call it before `setInput`.
- `XxeTest` checks that, with kxml2, an external entity such as `<!ENTITY xxe SYSTEM "file:///...">` is not resolved (parsing fails and
  the file content never appears) and that internal entities are not expanded. This is a property of the parser implementation plus
  the features above: with another implementation, check what it does with a DOCTYPE.
- Text values are read fully into memory (`nextText`); limit the size of the input you accept.

See [SECURITY.md](SECURITY.md) to report a vulnerability.

## Supply-chain protections

- Every dependency and Maven plugin has an exact version (properties in `pom.xml`); `maven-enforcer-plugin` bans dynamic versions and
  plugin versions left to Maven, and requires dependency convergence.
- The Maven wrapper pins the Maven distribution and its own jar by SHA-256.
- GitHub Actions are pinned by commit SHA, CI has read-only permissions, CodeQL (Java) runs weekly and on pull requests, and pull
  requests get a dependency review.
- Dependabot proposes weekly updates for Maven and GitHub Actions, with a 3-day cooldown (7 days for Maven majors).
- No binaries are committed.

## Documentation

The [documentation site](https://pcmnac.github.io/xPull/) has concepts, recipes, an API reference, an Android guide, a comparison with
StAX/SAX/DOM/JAXB and a security page; [llms.txt](./llms.txt) and the [agent skill](./skills/xpull/SKILL.md) are for AI assistants.
Also: [AGENTS.md](./AGENTS.md) (notes for coding agents), [docs/adr](./docs/adr/README.md) (decision records),
[the migration from 0.1](docs/migration.md) and [CONTRIBUTING.md](./CONTRIBUTING.md).

## License

MIT, see [LICENSE](LICENSE).

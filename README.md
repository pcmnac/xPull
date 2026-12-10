# xPull

**Intelligent pulling API for XML parsing.** A small Java library on top of the
[XmlPullParser](http://www.xmlpull.org/) API (`org.xmlpull.v1`) that lets you declare the tags you expect, in order, mark some of them
as required, and have each one turned into a typed value, instead of writing the usual `next()` / `getName()` / `nextText()` loop
by hand. It started as an Android library (the XmlPullParser API is part of Android) and has no other dependency.

It is not published to Maven Central; build it from source (below).

## Requirements

- JDK 21 or newer to build. The code itself uses only plain Java.
- An `XmlPullParser` implementation at run time: built into Android; on a plain JVM add one such as
  [kxml2](https://kxml.sourceforge.net/) (the tests use `net.sf.kxml:kxml2`). The API jar (`xmlpull:xmlpull`) is a `provided` dependency
  of this library, so it is not forced on Android projects.

## Build

```sh
./mvnw -B -ntp verify    # enforcer, compile, tests, jar, Spotless check, SpotBugs
./mvnw -B -ntp install   # install into your local Maven repository (groupId com.github.pcmnac, artifactId xpull)
```

The Maven wrapper downloads Maven itself and verifies it against the checksums in `.mvn/wrapper/maven-wrapper.properties`.

## Usage

Declare a `Tag` per child element you want, with a parser for its content, and let `XPull.parse` walk the document. For nested
objects write a `BaseTagParser` that runs `XPull.parse` again on its own children. This is the code of
[`ReadmeExampleTest`](src/test/java/com/google/code/xpull/ReadmeExampleTest.java), which runs in CI:

```java
// The parser for one <book>: title is required, year is optional.
class BookParser extends BaseTagParser<Book> {
  @Override
  protected Book doParse(XmlPullParser parser) throws XmlPullParserException, IOException {
    StringTag title = new StringTag("title", true); // required
    IntTag year = new IntTag("year"); // optional

    XPull.parse(parser, new Tag<?>[] {title, year}); // tags are read in this order

    return new Book(title.val(), year.val() == null ? 0 : year.val());
  }
}

// Reading <library><name>City</name><book>...</book><book>...</book></library>
XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
parser.nextTag(); // XPull starts on the root START_TAG

Tag<String> name = new Tag<String>("name", new StringTagParser(), true);
ListTag<Book> books = new ListTag<Book>(new Tag<Book>("book", new BookParser()));
XPull.parse(parser, new Tag<?>[] {name, books});

String libraryName = name.val();
List<Book> list = books.val();
```

More samples, as tests: a Maven `settings.xml` and an RSS feed ([`SamplesTest`](src/test/java/com/google/code/xpull/SamplesTest.java)).

### Behavior worth knowing (all covered by tests)

- Tags are matched **in the declared order**: after a tag matches, earlier ones are no longer searched. Unknown elements are skipped.
- A required tag that never shows up makes `XPull.parse` throw `RuntimeException("Missing required tag: <name>")`.
- Malformed or truncated XML surfaces as the parser's `XmlPullParserException`; calling `parse` when the parser is not on a start tag
  throws `XmlPullParserException("START TAG expected")`.
- Number and date parsers fail on bad text (`NumberFormatException`; `RuntimeException` wrapping `ParseException`).
  `BooleanTagParser` accepts `true`, `1` and `on` (case-insensitive for `on`).
- `ListTagParser` collects every matching child; `ITagHandler` callbacks receive each parsed value.

## Design notes

- `XPull` is the engine; `Tag<T>` couples an element name, an `ITagParser<T>` and a required flag. `parser/*TagParser` classes read
  the content (`String`, `Integer`, `Long`, `Boolean`, `Date`, `List`); `tag/*Tag` classes are conveniences that build the matching `Tag`.
- The library works on a streaming `XmlPullParser`, so memory stays flat for big documents.
- The original Android demo app (an RSS and a Maven `settings.xml` reader) was removed with its Eclipse/ADT files and committed jars;
  its pure-Java model classes live on as test fixtures under `src/test`.

## Security

xPull never creates an XML parser; it reads from the one you pass in, so the hardening of that parser is yours to set.
For untrusted XML use `SafeParsers`:

- `SafeParsers.newParser(Reader)` / `newParser(InputStream, encoding)` create a parser with DOCTYPE processing, validation and
  namespace processing turned off. `SafeParsers.harden(parser)` does the same for a parser you made (for example
  Android's `Xml.newPullParser()`); call it before `setInput`.
- `XxeTest` checks that, with kxml2, an external entity such as `<!ENTITY xxe SYSTEM "file:///...">` is not resolved (parsing fails and
  the file content never appears) and that internal entities are not expanded. This is a property of the parser implementation plus
  the features above: if you use another implementation, check what it does with a DOCTYPE.
- Parsers read the whole value of a tag into memory (`nextText`); limit the size of the input you accept.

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

[AGENTS.md](./AGENTS.md) (notes for coding agents), [docs/adr](./docs/adr/README.md) (decision records) and [CONTRIBUTING.md](./CONTRIBUTING.md).

## License

MIT, see [LICENSE](LICENSE).

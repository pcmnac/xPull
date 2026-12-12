# Getting started

## Install

On Maven Central (from 0.2.0):

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>xpull</artifactId>
  <version>0.2.0</version>
</dependency>
```

```groovy
implementation 'io.github.pcmnac:xpull:0.2.0'
```

xPull needs Java 17 or newer. The `XmlPullParser` API jar (`xmlpull:xmlpull`) is a `provided` dependency, so it is not forced on you.

- **Android:** the API and an implementation are part of the platform. Nothing else to add. See [Android](android.md).
- **JVM:** add the API and an implementation, for example [kxml2](https://kxml.sourceforge.net/):

```xml
<dependency><groupId>xmlpull</groupId><artifactId>xmlpull</artifactId><version>1.1.3.4a</version></dependency>
<dependency><groupId>net.sf.kxml</groupId><artifactId>kxml2</artifactId><version>2.3.0</version></dependency>
```

## A first document

Say you receive this, and you want the name and the books:

```xml
<library>
  <name>City</name>
  <book><title>Dune</title><year>1965</year></book>
  <book><title>Emma</title></book>
</library>
```

1. **Declare the tags.** Each tag is a name, how to read the element, and whether it is required.
2. **Get a parser.** `SafeParsers.newParser(reader)` creates one that does not resolve entities (see [Security](security.md)).
3. **Parse.** `XPull.parse(parser, tags...)` returns a `Result`; ask it with the same tag objects.

The complete, compiled version is in the [README](https://github.com/pcmnac/xPull#30-seconds) and in `ReadmeExampleTest`.

## What happens when it goes wrong

| Problem | What you get |
|---|---|
| The XML is malformed or truncated | the parser's `XmlPullParserException` |
| A required tag is absent | `XPullException`: `Missing required tag: age in <person> (line 3, column 10)` |
| A number or date is invalid | `XPullException` whose cause is the original exception |

`XPullException` is an `XmlPullParserException`, so one `catch` handles both.

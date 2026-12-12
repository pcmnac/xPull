# xPull

![xPull: an XML document, XPull.parse, a typed Result](images/hero.svg)

**Declarative XML reading for Java, on top of XmlPullParser.** You declare the tags you expect, mark some as required, and
`XPull.parse` turns the children of an element into typed values. No `next()` / `getName()` / `nextText()` loop to write by hand, and
the document is still read once, forward, with flat memory.

It works wherever an `XmlPullParser` exists: **Android** (built in) and the **JVM** (with kxml2 or another implementation). Java 17+,
no runtime dependency, MIT licensed.

!!! note "Status: stable (1.0)"
    The public API follows [Semantic Versioning](https://semver.org/): no breaking change before 2.0. It was redesigned for 1.0 ([migration notes](migration.md)). xPull is a small tool and is not meant to become an object mapper.

## 30 seconds

<!-- snippet:attributes -->
```java
record Book(int id, String title, String author) {}

static final Tag<String> BOOK_TITLE = Tag.text("title").required();

static final Tag<List<Book>> SHELF =
    Tag.list(
        Tag.of(
            "book",
            p -> {
              int id =
                  Attributes.requireInt(
                      p, "id"); // attributes first: the parser is on the start tag
              String author = Attributes.get(p, "author");
              Result r = XPull.parse(p, BOOK_TITLE);
              return new Book(id, r.get(BOOK_TITLE), author);
            }));
```

<!-- snippet:attributes-use -->
```java
Result shelf = XPull.parse(SafeParsers.newParser(new StringReader(xml)), SHELF);
List<Book> books = shelf.get(SHELF);
```

Tags are immutable constants: declare them once and reuse them for every document and from any thread. Everything above is compiled and
run by the test suite ([`RecipesTest`](https://github.com/pcmnac/xPull/blob/main/src/test/java/io/github/pcmnac/xpull/RecipesTest.java)).

## Where to go next

| | |
|---|---|
| [Getting started](getting-started.md) | Install, a first document, running on a JVM or on Android |
| [Concepts](concepts.md) | Tag, TagParser, Result, matching, order, paths |
| [Recipes](recipes.md) | Attributes, namespaces, sequence order, errors, big documents |
| [API reference](api.md) | Every public type and method |
| [Android](android.md) | Using it in an Android app |
| [Architecture](architecture.md) | Components and how a document flows through |
| [Comparison](comparison.md) | When to use it, and when StAX, JAXB or Jackson are better |
| [Security](security.md) | XXE, entity expansion and size limits |
| [FAQ and limitations](faq.md) | What it does not do |

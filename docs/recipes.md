# Recipes

Every Java block on this page is the code of [`RecipesTest`](https://github.com/pcmnac/xPull/blob/main/src/test/java/io/github/pcmnac/xpull/RecipesTest.java);
CI fails if they differ.

## Attributes

Attributes are read from the parser at the start tag, so read them **before** the content. `Attributes` gives typed, checked access:
`get` (null when absent), `require` (an `XPullException` when absent), `getInt`, `requireInt`, `getLong`, `getBoolean`.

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

## Namespaces

Ask for a namespace-aware parser and restrict the tag with `inNamespace`. For a path, the namespace applies to the last element;
the wrappers match by name in any namespace. Without `inNamespace` a tag matches by local name in any namespace.

<!-- snippet:namespaces -->
```java
String dc = "http://purl.org/dc/elements/1.1/";
Tag<String> creator = Tag.text("channel/item/creator").inNamespace(dc);
Tag<String> title = Tag.text("channel/title");

XmlPullParser p = SafeParsers.newParser(new StringReader(xml), true); // namespace aware
Result r = XPull.parse(p, title, creator);
```

## When the order is part of the contract

<!-- snippet:sequence -->
```java
Tag<String> head = Tag.text("head").required();
Tag<List<String>> rows = Tag.list(Tag.text("row"));

// the document must be: head, then rows; anything else is skipped
Result r =
    XPull.parse(
        SafeParsers.newParser(
            new StringReader("<t><head>H</head><row>a</row><x/><row>b</row></t>")),
        Order.SEQUENCE,
        head,
        rows);
```

## Errors with a position

<!-- snippet:errors -->
```java
Tag<Integer> age = Tag.integer("age").required();

try {
  XPull.parse(
      SafeParsers.newParser(new StringReader("<person>\n  <age>old</age>\n</person>")), age);
} catch (XPullException e) {
  // the document is well-formed but does not fit what was declared
  String where = e.getLineNumber() + ":" + e.getColumnNumber();
  // e.getMessage(): Invalid integer in <age>: 'old' (line 2, column 17), the end of the element
}
```

The position is where the parser was when the problem was found, which for a bad value is the end of its element. Malformed or
truncated XML is not an `XPullException`: it is the parser's own `XmlPullParserException`, so catching `XmlPullParserException`
handles both.

## Big documents without keeping the items

A `TagParser` may return `null` and keep nothing. Process each element as it is read and the memory stays flat however long the
document is.

<!-- snippet:streaming -->
```java
AtomicInteger warnings = new AtomicInteger();
Tag<Void> entry =
    Tag.of(
        "entry",
        p -> {
          if ("warn".equals(Attributes.get(p, "level"))) {
            warnings.incrementAndGet();
          }
          p.nextText(); // consume the element, keep nothing
          return null;
        });

XPull.parse(SafeParsers.newParser(new StringReader(xml.toString())), entry);
```

The test reads 50 000 entries this way.

## Tags as constants

Declare tags as `static final` fields. They are immutable and hold no result, so the same constants serve every document and every
thread (`XPullTest` parses 200 documents on four threads with the same tags).

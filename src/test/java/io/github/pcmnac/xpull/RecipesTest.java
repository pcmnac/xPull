package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * The recipes of the documentation. Code between {@code [start:name]} and {@code [end:name]} is
 * quoted in {@code docs/}; {@code scripts/check-snippets.py} fails when they differ.
 */
class RecipesTest {

  private static XmlPullParser parser(String xml) throws XmlPullParserException {
    return SafeParsers.newParser(new StringReader(xml));
  }

  // [start:attributes]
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

  // [end:attributes]

  @Test
  void attributes() throws Exception {
    String xml =
        "<shelf><book id=\"1\" author=\"Herbert\"><title>Dune</title></book>"
            + "<book id=\"2\"><title>Emma</title></book></shelf>";

    // [start:attributes-use]
    Result shelf = XPull.parse(SafeParsers.newParser(new StringReader(xml)), SHELF);
    List<Book> books = shelf.get(SHELF);
    // [end:attributes-use]

    assertThat(books).containsExactly(new Book(1, "Dune", "Herbert"), new Book(2, "Emma", null));
  }

  @Test
  void namespaces() throws Exception {
    String xml =
        "<rss xmlns:dc=\"http://purl.org/dc/elements/1.1/\"><channel><title>Feed</title>"
            + "<item><title>First</title><dc:creator>Ana</dc:creator></item></channel></rss>";

    // [start:namespaces]
    String dc = "http://purl.org/dc/elements/1.1/";
    Tag<String> creator = Tag.text("channel/item/creator").inNamespace(dc);
    Tag<String> title = Tag.text("channel/title");

    XmlPullParser p = SafeParsers.newParser(new StringReader(xml), true); // namespace aware
    Result r = XPull.parse(p, title, creator);
    // [end:namespaces]

    assertThat(r.get(title)).isEqualTo("Feed");
    assertThat(r.get(creator)).isEqualTo("Ana");
  }

  @Test
  void sequence() throws Exception {
    // [start:sequence]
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
    // [end:sequence]

    assertThat(r.get(head)).isEqualTo("H");
    assertThat(r.get(rows)).containsExactly("a", "b");
  }

  @Test
  void errors() throws Exception {
    // [start:errors]
    Tag<Integer> age = Tag.integer("age").required();

    try {
      XPull.parse(
          SafeParsers.newParser(new StringReader("<person>\n  <age>old</age>\n</person>")), age);
    } catch (XPullException e) {
      // the document is well-formed but does not fit what was declared
      String where = e.getLineNumber() + ":" + e.getColumnNumber();
      // e.getMessage(): Invalid integer in <age>: 'old' (line 2, column 17), the end of the element
    }
    // [end:errors]

    assertThatThrownBy(() -> XPull.parse(parser("<person>\n  <age>old</age>\n</person>"), age))
        .isInstanceOf(XPullException.class)
        .hasMessage("Invalid integer in <age>: 'old' (line 2, column 17)");
    assertThatThrownBy(() -> XPull.parse(parser("<person><age>1"), age))
        .isInstanceOf(XmlPullParserException.class); // truncated: not an XPullException
  }

  @Test
  void streamingWithoutKeepingTheItems() throws Exception {
    StringBuilder xml = new StringBuilder("<log>");
    for (int i = 0; i < 50_000; i++) {
      xml.append("<entry level=\"").append(i % 2 == 0 ? "warn" : "info").append("\">m</entry>");
    }
    xml.append("</log>");

    // [start:streaming]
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
    // [end:streaming]

    assertThat(warnings.get()).isEqualTo(25_000);
  }
}

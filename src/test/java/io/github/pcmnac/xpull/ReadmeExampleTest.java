package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

/** The code of the README "Usage" section. Keep both in sync. */
class ReadmeExampleTest {

  // README: the model and its tags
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

  @Test
  void theReadmeExampleWorks() throws Exception {
    String xml =
        "<library><name>City</name>"
            + "<book><title>Dune</title><year>1965</year></book>"
            + "<book><title>Emma</title></book></library>";

    // README: usage
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    Result library = XPull.parse(parser, NAME, BOOKS);

    String name = library.get(NAME);
    List<Book> books = library.get(BOOKS);
    // README: end

    assertThat(name).isEqualTo("City");
    assertThat(books).extracting(Book::title).containsExactly("Dune", "Emma");
    assertThat(books).extracting(Book::year).containsExactly(1965, 0);
  }
}

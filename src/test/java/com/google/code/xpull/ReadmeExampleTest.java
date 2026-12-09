package com.google.code.xpull;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.code.xpull.parser.BaseTagParser;
import com.google.code.xpull.parser.StringTagParser;
import com.google.code.xpull.tag.IntTag;
import com.google.code.xpull.tag.ListTag;
import com.google.code.xpull.tag.StringTag;
import com.google.code.xpull.util.SafeParsers;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/** The code of the README "Usage" section. Keep both in sync. */
class ReadmeExampleTest {

  // README: the model and its parser
  static class Book {
    final String title;
    final int year;

    Book(String title, int year) {
      this.title = title;
      this.year = year;
    }
  }

  static class BookParser extends BaseTagParser<Book> {
    @Override
    protected Book doParse(XmlPullParser parser) throws XmlPullParserException, IOException {
      StringTag title = new StringTag("title", true); // required
      IntTag year = new IntTag("year"); // optional

      XPull.parse(parser, new Tag<?>[] {title, year}); // tags are read in this order

      return new Book(title.val(), year.val() == null ? 0 : year.val());
    }
  }

  @Test
  void theReadmeExampleWorks() throws Exception {
    String xml =
        "<library><name>City</name>"
            + "<book><title>Dune</title><year>1965</year></book>"
            + "<book><title>Emma</title></book></library>";

    // README: usage
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    parser.nextTag(); // XPull starts on the root START_TAG

    Tag<String> name = new Tag<String>("name", new StringTagParser(), true);
    ListTag<Book> books = new ListTag<Book>(new Tag<Book>("book", new BookParser()));
    XPull.parse(parser, new Tag<?>[] {name, books});

    String libraryName = name.val();
    List<Book> list = books.val();
    // README: end

    assertThat(libraryName).isEqualTo("City");
    assertThat(list).extracting(b -> b.title).containsExactly("Dune", "Emma");
    assertThat(list).extracting(b -> b.year).containsExactly(1965, 0);
  }
}

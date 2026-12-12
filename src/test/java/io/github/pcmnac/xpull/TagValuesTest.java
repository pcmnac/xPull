package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

class TagValuesTest {

  private static <T> T read(Tag<T> tag, String element) throws Exception {
    XmlPullParser parser = SafeParsers.newParser(new StringReader("<r>" + element + "</r>"));
    return XPull.parse(parser, tag).get(tag);
  }

  @Test
  void textDecodesTheBuiltInEntitiesAndKeepsTheDocumentText() throws Exception {
    assertThat(read(Tag.text("a"), "<a> x &amp; y &lt;z&gt; </a>")).isEqualTo(" x & y <z> ");
  }

  @Test
  void booleanAcceptsTrueOneAndOn() throws Exception {
    Tag<Boolean> b = Tag.bool("a");

    assertThat(read(b, "<a>true</a>")).isTrue();
    assertThat(read(b, "<a> 1 </a>")).isTrue();
    assertThat(read(b, "<a>ON</a>")).isTrue();
    assertThat(read(b, "<a>no</a>")).isFalse();
    assertThat(read(b, "<a/>")).isFalse();
  }

  @Test
  void numbersIgnoreSurroundingWhitespaceAndRejectGarbageWithThePosition() throws Exception {
    assertThat(read(Tag.integer("a"), "<a> 41 </a>")).isEqualTo(41);
    assertThat(read(Tag.longValue("a"), "<a>9007199254740993</a>")).isEqualTo(9007199254740993L);

    assertThatThrownBy(() -> read(Tag.integer("age"), "<age>abc</age>"))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("Invalid integer in <age>: 'abc'")
        .hasCauseInstanceOf(NumberFormatException.class);
    assertThatThrownBy(() -> read(Tag.longValue("a"), "<a>12x</a>"))
        .isInstanceOf(XPullException.class);
    assertThatThrownBy(() -> read(Tag.integer("a"), "<a/>")).isInstanceOf(XPullException.class);
  }

  @Test
  void dateUsesThePatternStrictlyAndRejectsOtherText() throws Exception {
    Date date = read(Tag.date("d"), "<d>2013-09-30</d>");

    assertThat(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
        .isEqualTo(LocalDate.of(2013, 9, 30));
    assertThatThrownBy(() -> read(Tag.date("d"), "<d>30/09/2013</d>"))
        .isInstanceOf(XPullException.class)
        .hasMessageContaining("expected yyyy-MM-dd");
    assertThatThrownBy(() -> read(Tag.date("d"), "<d>2013-02-30</d>"))
        .isInstanceOf(XPullException.class);
    assertThat(read(Tag.date("d", "dd/MM/yyyy"), "<d>30/09/2013</d>")).isNotNull();
  }

  @Test
  void javaTimeValuesAreIsoFormatted() throws Exception {
    assertThat(read(Tag.localDate("d"), "<d>2013-09-30</d>")).isEqualTo(LocalDate.of(2013, 9, 30));
    assertThat(read(Tag.instant("t"), "<t>2013-09-30T10:15:30Z</t>"))
        .isEqualTo(Instant.parse("2013-09-30T10:15:30Z"));
    assertThatThrownBy(() -> read(Tag.localDate("d"), "<d>x</d>"))
        .isInstanceOf(XPullException.class);
    assertThatThrownBy(() -> read(Tag.instant("t"), "<t>x</t>")).isInstanceOf(XPullException.class);
  }

  @Test
  void aValueTagOnAnElementWithChildrenFailsAsMalformed() {
    assertThatThrownBy(() -> read(Tag.text("a"), "<a><b/></a>"))
        .isInstanceOf(org.xmlpull.v1.XmlPullParserException.class);
  }
}

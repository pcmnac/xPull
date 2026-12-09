package com.google.code.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.code.xpull.parser.BooleanTagParser;
import com.google.code.xpull.parser.DateTagParser;
import com.google.code.xpull.parser.ListTagParser;
import com.google.code.xpull.parser.LongTagParser;
import com.google.code.xpull.parser.StringTagParser;
import com.google.code.xpull.util.SafeParsers;
import java.io.StringReader;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

class TagParsersTest {

  private static XmlPullParser open(String xml) throws Exception {
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    parser.nextTag();
    return parser;
  }

  @Test
  void stringParserDecodesTheBuiltInEntities() throws Exception {
    assertThat(new StringTagParser().parse(open("<a>x &amp; y &lt;z&gt;</a>")))
        .isEqualTo("x & y <z>");
  }

  @Test
  void booleanParserAcceptsTrueOneAndOn() throws Exception {
    BooleanTagParser parser = new BooleanTagParser();

    assertThat(parser.parse(open("<a>true</a>"))).isTrue();
    assertThat(parser.parse(open("<a> 1 </a>"))).isTrue();
    assertThat(parser.parse(open("<a>ON</a>"))).isTrue();
    assertThat(parser.parse(open("<a>no</a>"))).isFalse();
  }

  @Test
  void longParserReadsBigValuesAndRejectsGarbage() throws Exception {
    assertThat(new LongTagParser().parse(open("<a>9007199254740993</a>")))
        .isEqualTo(9007199254740993L);
    assertThatThrownBy(() -> new LongTagParser().parse(open("<a>12x</a>")))
        .isInstanceOf(NumberFormatException.class);
  }

  @Test
  void dateParserUsesThePatternAndRejectsOtherText() throws Exception {
    Date date = new DateTagParser("yyyy-MM-dd").parse(open("<d>2013-09-30</d>"));

    assertThat(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
        .isEqualTo(LocalDate.of(2013, 9, 30));
    assertThatThrownBy(() -> new DateTagParser("yyyy-MM-dd").parse(open("<d>30/09/2013</d>")))
        .isInstanceOf(RuntimeException.class)
        .hasCauseInstanceOf(ParseException.class);
  }

  @Test
  void handlersReceiveTheParsedValue() throws Exception {
    List<String> seen = new ArrayList<String>();

    new StringTagParser(seen::add).parse(open("<a>hello</a>"));

    assertThat(seen).containsExactly("hello");
  }

  @Test
  void listParserCollectsEveryMatchingChild() throws Exception {
    XmlPullParser parser = open("<list><i>a</i><x>no</x><i>b</i><i>c</i></list>");

    List<String> items = new ListTagParser<String>("i", new StringTagParser()).parse(parser);

    assertThat(items).containsExactly("a", "b", "c");
  }
}

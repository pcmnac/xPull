package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.StringReader;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

class AttributesTest {

  private static XmlPullParser open(String xml) throws Exception {
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    parser.nextTag();
    return parser;
  }

  @Test
  void readsOptionalAndRequiredAttributes() throws Exception {
    XmlPullParser p =
        open("<book id=\"7\" year=\"1965\" big=\"9007199254740993\" ok=\"on\" title=\"Dune\"/>");

    assertThat(Attributes.get(p, "title")).isEqualTo("Dune");
    assertThat(Attributes.get(p, "none")).isNull();
    assertThat(Attributes.require(p, "title")).isEqualTo("Dune");
    assertThat(Attributes.getInt(p, "year")).isEqualTo(1965);
    assertThat(Attributes.getInt(p, "none")).isNull();
    assertThat(Attributes.requireInt(p, "id")).isEqualTo(7);
    assertThat(Attributes.getLong(p, "big")).isEqualTo(9007199254740993L);
    assertThat(Attributes.getLong(p, "none")).isNull();
    assertThat(Attributes.getBoolean(p, "ok")).isTrue();
    assertThat(Attributes.getBoolean(p, "none")).isNull();
  }

  @Test
  void aMissingRequiredAttributeAndABadNumberAreReported() throws Exception {
    XmlPullParser p = open("<book year=\"abc\"/>");

    assertThatThrownBy(() -> Attributes.require(p, "id"))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("Missing attribute 'id' in <book>");
    assertThatThrownBy(() -> Attributes.requireInt(p, "id")).isInstanceOf(XPullException.class);
    assertThatThrownBy(() -> Attributes.getInt(p, "year"))
        .isInstanceOf(XPullException.class)
        .hasMessageContaining("attribute 'year' of <book>");
    assertThatThrownBy(() -> Attributes.getLong(p, "year")).isInstanceOf(XPullException.class);
  }

  @Test
  void attributesAreAvailableToATagParser() throws Exception {
    Tag<String> book =
        Tag.of(
            "book",
            p -> {
              String id = Attributes.require(p, "id");
              return id + ":" + p.nextText();
            });

    Result r = XPull.parse(open("<shelf><book id=\"1\">Dune</book></shelf>"), book);

    assertThat(r.get(book)).isEqualTo("1:Dune");
  }
}

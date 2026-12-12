package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.From;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.Size;
import org.xmlpull.v1.XmlPullParser;

/** Properties that must hold for any document, not just the hand-picked ones. */
class XPullPropertiesTest {

  private static final Tag<String> TITLE = Tag.text("title");
  private static final Tag<Integer> COUNT = Tag.integer("count");
  private static final Tag<List<String>> ITEMS = Tag.list(Tag.text("item"));

  @Provide
  Arbitrary<String> texts() {
    // any text without leading/trailing whitespace that XML 1.0 can carry
    return Arbitraries.strings()
        .withCharRange('a', 'z')
        .withCharRange('A', 'Z')
        .withCharRange('0', '9')
        .withChars('&', '<', '>', '"', '\'', 'é', 'ñ', '日', ' ')
        .ofMinLength(1)
        .ofMaxLength(40)
        .map(String::strip)
        .filter(t -> !t.isEmpty());
  }

  private static String escape(String t) {
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private static XmlPullParser root(String xml) throws Exception {
    XmlPullParser p = SafeParsers.newParser(new StringReader(xml));
    p.nextTag();
    return p;
  }

  @Property
  void textRoundTripsThroughEscaping(@ForAll("texts") String text) throws Exception {
    Result r = XPull.parse(root("<r><title>" + escape(text) + "</title></r>"), TITLE);
    assertThat(r.get(TITLE)).isEqualTo(text);
  }

  @Property
  void listKeepsEveryItemInDocumentOrder(@ForAll @Size(max = 8) List<@From("texts") String> items)
      throws Exception {
    StringBuilder xml = new StringBuilder("<r>");
    items.forEach(i -> xml.append("<item>").append(escape(i)).append("</item>"));
    xml.append("</r>");
    assertThat(XPull.parse(root(xml.toString()), ITEMS).get(ITEMS)).isEqualTo(items);
  }

  @Property
  void unknownElementsAnywhereAreSkipped(@ForAll("texts") String text, @ForAll int noise)
      throws Exception {
    String junk =
        "<x" + Math.abs(noise % 100) + "><title>nope</title><y/></x" + Math.abs(noise % 100) + ">";
    String xml =
        "<r>" + junk + "<title>" + escape(text) + "</title>" + junk + "<count>7</count></r>";
    Result r = XPull.parse(root(xml), TITLE, COUNT);
    assertThat(r.get(TITLE)).isEqualTo(text);
    assertThat(r.get(COUNT)).isEqualTo(7);
  }

  @Property
  void integersAreReadBackWithSurroundingWhitespace(@ForAll int n) throws Exception {
    Result r = XPull.parse(root("<r><count>  " + n + "\n</count></r>"), COUNT);
    assertThat(r.get(COUNT)).isEqualTo(n);
  }

  @Property
  void everyRequiredTagMissingFailsWithItsPath(@ForAll("texts") String text) throws Exception {
    List<String> seen = new ArrayList<>();
    try {
      XPull.parse(
          root("<r><title>" + escape(text) + "</title></r>"), TITLE, Tag.text("gone").required());
    } catch (XPullException e) {
      seen.add(e.getMessage());
    }
    assertThat(seen).singleElement().asString().contains("gone");
  }
}

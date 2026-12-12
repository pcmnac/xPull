package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

class XPullTest {

  private static XmlPullParser open(String xml) throws XmlPullParserException, IOException {
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    parser.nextTag();
    return parser;
  }

  @Test
  void readsTheDeclaredTagsAndSkipsTheOthersWithTheirContent() throws Exception {
    Tag<String> name = Tag.text("name");
    Tag<Integer> age = Tag.integer("age");

    Result r =
        XPull.parse(
            open(
                "<person><unknown><name>deep</name></unknown><name>Ana</name><age>41</age></person>"),
            name,
            age);

    // the <name> inside <unknown> is not a child of <person>, so it is not matched
    assertThat(r.get(name)).isEqualTo("Ana");
    assertThat(r.get(age)).isEqualTo(41);
  }

  @Test
  void movesToTheRootElementWhenTheParserHasNotStarted() throws Exception {
    Tag<String> a = Tag.text("a");

    Result r = XPull.parse(SafeParsers.newParser(new StringReader("<r><a>x</a></r>")), a);

    assertThat(r.get(a)).isEqualTo("x");
  }

  @Test
  void leavesTheParserOnTheEndTagOfTheElement() throws Exception {
    XmlPullParser parser = open("<r><a>x</a></r>");

    XPull.parse(parser, Tag.text("a"));

    assertThat(parser.getEventType()).isEqualTo(XmlPullParser.END_TAG);
    assertThat(parser.getName()).isEqualTo("r");
  }

  @Test
  void optionalTagsThatAreAbsentAreNullAndListsAreEmpty() throws Exception {
    Tag<String> nick = Tag.text("nick");
    Tag<List<String>> tags = Tag.list(Tag.text("tag"));

    Result r = XPull.parse(open("<person/>"), nick, tags);

    assertThat(r.get(nick)).isNull();
    assertThat(r.find(nick)).isEmpty();
    assertThat(r.has(nick)).isFalse();
    assertThat(r.get(tags)).isEmpty();
  }

  @Test
  void aMissingRequiredTagIsReportedWithItsPosition() throws Exception {
    Tag<String> name = Tag.text("name").required();
    Tag<String> age = Tag.text("age").required();
    XmlPullParser parser = open("<person>\n<name>Ana</name>\n</person>");

    assertThatThrownBy(() -> XPull.parse(parser, name, age))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("Missing required tag: age in <person>")
        .hasMessageContaining("line 3")
        .satisfies(e -> assertThat(((XPullException) e).getLineNumber()).isEqualTo(3));
  }

  @Test
  void aRequiredListNeedsAtLeastOneElement() throws Exception {
    Tag<List<String>> items = Tag.list(Tag.text("i").required());

    assertThatThrownBy(() -> XPull.parse(open("<r/>"), items)).isInstanceOf(XPullException.class);
    assertThat(XPull.parse(open("<r><i>a</i></r>"), items).get(items)).containsExactly("a");
  }

  @Test
  void anyOrderMatchesWhateverTheOrderOfTheChildren() throws Exception {
    Tag<String> first = Tag.text("first");
    Tag<String> second = Tag.text("second");

    Result r = XPull.parse(open("<r><second>2</second><first>1</first></r>"), first, second);

    assertThat(r.get(first)).isEqualTo("1");
    assertThat(r.get(second)).isEqualTo("2");
  }

  @Test
  void theLastOccurrenceOfASingleTagWins() throws Exception {
    Tag<String> a = Tag.text("a");

    assertThat(XPull.parse(open("<r><a>1</a><a>2</a></r>"), a).get(a)).isEqualTo("2");
  }

  @Test
  void sequenceOrderMakesTheDeclarationOrderPartOfTheContract() throws Exception {
    Tag<String> first = Tag.text("first");
    Tag<String> second = Tag.text("second");

    Result r =
        XPull.parse(
            open("<r><second>2</second><first>1</first></r>"), Order.SEQUENCE, first, second);

    // once "second" matched, the search moved past "first"
    assertThat(r.get(second)).isEqualTo("2");
    assertThat(r.get(first)).isNull();
  }

  @Test
  void sequenceOrderDoesNotJumpOverARequiredTag() throws Exception {
    Tag<String> must = Tag.text("must").required();
    Tag<String> later = Tag.text("later");

    assertThatThrownBy(
            () -> XPull.parse(open("<r><later>x</later></r>"), Order.SEQUENCE, must, later))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("Missing required tag: must");
  }

  @Test
  void sequenceOrderKeepsCollectingAList() throws Exception {
    Tag<String> head = Tag.text("head");
    Tag<List<String>> items = Tag.list(Tag.text("i"));

    Result r =
        XPull.parse(open("<r><head>h</head><i>a</i><x/><i>b</i></r>"), Order.SEQUENCE, head, items);

    assertThat(r.get(items)).containsExactly("a", "b");
  }

  @Test
  void aPathEntersTheWrappersAndSkipsEverythingElse() throws Exception {
    Tag<List<String>> names = Tag.list(Tag.text("people/person/name"));
    Tag<String> title = Tag.text("title");

    Result r =
        XPull.parse(
            open(
                "<r><title>T</title><people><x><name>no</name></x><person><name>Ana</name></person>"
                    + "<person><name>Bia</name></person></people><name>no</name></r>"),
            names,
            title);

    assertThat(r.get(names)).containsExactly("Ana", "Bia");
    assertThat(r.get(title)).isEqualTo("T");
  }

  @Test
  void aRequiredTagInsideAPathIsStillRequired() throws Exception {
    Tag<String> id = Tag.text("a/b/id").required();

    assertThatThrownBy(() -> XPull.parse(open("<r><a><b/></a></r>"), id))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("Missing required tag: a/b/id");
  }

  @Test
  void nestedObjectsAreReadWithTheSameApi() throws Exception {
    Tag<String> street = Tag.text("street").required();
    Tag<String> city = Tag.text("city");
    Tag<String> address =
        Tag.of(
            "address",
            p -> {
              Result r = XPull.parse(p, street, city);
              return r.get(street) + ", " + r.get(city);
            });

    Result r =
        XPull.parse(
            open("<p><address><street>Main</street><city>Rio</city></address></p>"), address);

    assertThat(r.get(address)).isEqualTo("Main, Rio");
  }

  @Test
  void malformedAndTruncatedXmlFailWithAnXmlPullParserException() {
    Tag<String> name = Tag.text("name");

    assertThatThrownBy(() -> XPull.parse(open("<person><name>Ana</person>"), name))
        .isInstanceOf(XmlPullParserException.class);
    assertThatThrownBy(() -> XPull.parse(open("<person><name>An"), name))
        .isInstanceOf(XmlPullParserException.class);
    assertThatThrownBy(() -> XPull.parse(open("<person><skipped><deep>"), name))
        .isInstanceOf(XmlPullParserException.class);
  }

  @Test
  void theParserMustBeOnAStartTagOrAtTheStartOfTheDocument() throws Exception {
    XmlPullParser parser = open("<a>t</a>");
    parser.next(); // TEXT

    assertThatThrownBy(() -> XPull.parse(parser, Tag.text("a")))
        .isInstanceOf(XPullException.class)
        .hasMessageStartingWith("START TAG expected");
  }

  @Test
  void aTagParserThatDoesNotStopOnItsEndTagIsReported() throws Exception {
    Tag<String> bad = Tag.of("a", p -> "x"); // never consumes the element

    assertThatThrownBy(() -> XPull.parse(open("<r><a>t</a></r>"), bad))
        .isInstanceOf(XPullException.class)
        .hasMessageContaining("must stop on the end tag");
  }

  @Test
  void invalidDeclarationsAreRejectedEarly() {
    assertThatThrownBy(() -> Tag.text("")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Tag.text("a//b")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Tag.text(" a")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Tag.list(Tag.list(Tag.text("a"))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> XPull.parse(null, Tag.text("a")))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void declaringTheSameTagTwiceOrAPathAndItsPrefixIsRejected() throws Exception {
    XmlPullParser parser = open("<r/>");

    assertThatThrownBy(() -> XPull.parse(parser, Tag.text("a"), Tag.integer("a")))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> XPull.parse(parser, Tag.text("a"), Tag.text("a/b")))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void tagsPrintTheirCardinality() {
    assertThat(Tag.text("a")).hasToString("<a?/>");
    assertThat(Tag.text("a").required()).hasToString("<a/>");
    assertThat(Tag.list(Tag.text("a"))).hasToString("<a*/>");
    assertThat(Tag.list(Tag.text("a").required())).hasToString("<a+/>");
  }

  @Test
  void namespacesAreMatchedWhenTheTagAsksForOne() throws Exception {
    String xml =
        "<r xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns=\"urn:x\">"
            + "<title>plain</title><dc:title>dublin</dc:title></r>";
    Tag<String> dc = Tag.text("title").inNamespace("http://purl.org/dc/elements/1.1/");
    Tag<String> own = Tag.text("title").inNamespace("urn:x");
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml), true);
    parser.nextTag();

    Result r = XPull.parse(parser, dc, own);

    assertThat(r.get(dc)).isEqualTo("dublin");
    assertThat(r.get(own)).isEqualTo("plain");
  }

  @Test
  void declaredTagsAreReusableAcrossDocumentsAndThreads() throws Exception {
    Tag<Integer> n = Tag.integer("n").required();
    Tag<List<String>> items = Tag.list(Tag.text("i"));
    ExecutorService pool = Executors.newFixedThreadPool(4);
    try {
      List<Future<Boolean>> futures = new ArrayList<>();
      for (int i = 0; i < 200; i++) {
        final int k = i;
        futures.add(
            pool.submit(() -> {
              Result r = XPull.parse(open("<r><n>" + k + "</n><i>a" + k + "</i></r>"), n, items);
              return r.get(n) == k && r.get(items).equals(List.of("a" + k));
            }));
      }
      for (Future<Boolean> f : futures) {
        assertThat(f.get()).isTrue();
      }
    } finally {
      pool.shutdownNow();
    }
  }
}

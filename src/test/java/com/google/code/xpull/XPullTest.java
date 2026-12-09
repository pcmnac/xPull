package com.google.code.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.code.xpull.tag.IntTag;
import com.google.code.xpull.tag.ListTag;
import com.google.code.xpull.tag.StringTag;
import com.google.code.xpull.test.maven.Server;
import com.google.code.xpull.test.maven.ServerTagParser;
import com.google.code.xpull.util.SafeParsers;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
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
  void readsTheDeclaredTagsAndIgnoresTheOthers() throws Exception {
    StringTag name = new StringTag("name");
    IntTag age = new IntTag("age");
    XmlPullParser parser =
        open("<person><unknown><deep>x</deep></unknown><name>Ana</name><age>41</age></person>");

    XPull.parse(parser, new Tag<?>[] {name, age});

    assertThat(name.val()).isEqualTo("Ana");
    assertThat(age.val()).isEqualTo(41);
  }

  @Test
  void optionalTagsThatAreAbsentStayNull() throws Exception {
    StringTag name = new StringTag("name");
    StringTag nick = new StringTag("nick");

    XPull.parse(open("<person><name>Ana</name></person>"), new Tag<?>[] {name, nick});

    assertThat(name.val()).isEqualTo("Ana");
    assertThat(nick.val()).isNull();
  }

  @Test
  void aMissingRequiredTagIsReported() throws Exception {
    StringTag name = new StringTag("name", true);
    StringTag age = new StringTag("age", true);
    XmlPullParser parser = open("<person><name>Ana</name></person>");

    assertThatThrownBy(() -> XPull.parse(parser, new Tag<?>[] {name, age}))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("Missing required tag: age");
  }

  @Test
  void tagsAreMatchedInTheDeclaredOrder() throws Exception {
    StringTag first = new StringTag("first");
    StringTag second = new StringTag("second");

    XPull.parse(open("<r><second>2</second><first>1</first></r>"), new Tag<?>[] {first, second});

    // Once "second" matched, the search moves past "first": the order is part of the contract.
    assertThat(second.val()).isEqualTo("2");
    assertThat(first.val()).isNull();
  }

  @Test
  void malformedXmlFailsWithAnXmlPullParserException() {
    StringTag name = new StringTag("name");

    assertThatThrownBy(() -> XPull.parse(open("<person><name>Ana</person>"), new Tag<?>[] {name}))
        .isInstanceOf(XmlPullParserException.class);
  }

  @Test
  void truncatedXmlFailsWithAnXmlPullParserException() {
    StringTag name = new StringTag("name");

    assertThatThrownBy(() -> XPull.parse(open("<person><name>An"), new Tag<?>[] {name}))
        .isInstanceOf(XmlPullParserException.class);
  }

  @Test
  void theParserMustBeOnAStartTag() throws Exception {
    XmlPullParser parser = SafeParsers.newParser(new StringReader("<a/>"));

    assertThatThrownBy(() -> XPull.parse(parser, new StringTag("a")))
        .isInstanceOf(XmlPullParserException.class)
        .hasMessageContaining("START TAG expected");
  }

  @Test
  void aNumberThatIsNotANumberFails() {
    IntTag age = new IntTag("age");

    assertThatThrownBy(() -> XPull.parse(open("<p><age>abc</age></p>"), new Tag<?>[] {age}))
        .isInstanceOf(NumberFormatException.class);
  }

  @Test
  void readsRepeatedElementsAsAList() throws Exception {
    ListTag<Server> servers =
        new ListTag<Server>(new Tag<Server>("server", new ServerTagParser()), true);
    XmlPullParser parser =
        open(
            "<servers><server><id>a</id><username>u</username><password>p</password></server>"
                + "<server><id>b</id></server></servers>");

    XPull.parse(parser, new Tag<?>[] {servers});

    List<Server> list = servers.val();
    assertThat(list).extracting(Server::getId).containsExactly("a", "b");
    assertThat(list.get(0).getUsername()).isEqualTo("u");
    assertThat(list.get(1).getUsername()).isNull();
  }
}

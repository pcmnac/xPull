package com.google.code.xpull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.code.xpull.tag.StringTag;
import com.google.code.xpull.util.SafeParsers;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/** Documents that parsers from {@link SafeParsers} never resolve entities defined in a DOCTYPE. */
class XxeTest {

  private static final String CANARY = "CANARY-CONTENT-MUST-NOT-LEAK";

  @Test
  void anExternalFileEntityIsNotResolved(@TempDir Path dir) throws Exception {
    Path secret = dir.resolve("secret.txt");
    Files.writeString(secret, CANARY, StandardCharsets.UTF_8);
    String xml =
        "<?xml version=\"1.0\"?><!DOCTYPE d [<!ENTITY xxe SYSTEM \""
            + secret.toUri()
            + "\">]><d><a>&xxe;</a></d>";
    StringTag a = new StringTag("a");

    assertThatThrownBy(() -> XPull.parse(open(xml), new Tag<?>[] {a}))
        .isInstanceOf(XmlPullParserException.class)
        .satisfies(e -> assertThat(e.getMessage()).doesNotContain(CANARY));
    assertThat(a.val()).isNull();
  }

  @Test
  void anInternalEntityIsNotExpandedEither() {
    String xml = "<!DOCTYPE d [<!ENTITY big \"AAAA\">]><d><a>&big;</a></d>";
    StringTag a = new StringTag("a");

    assertThatThrownBy(() -> XPull.parse(open(xml), new Tag<?>[] {a}))
        .isInstanceOf(XmlPullParserException.class);
    assertThat(a.val()).isNull();
  }

  @Test
  void aDoctypeWithoutEntityReferencesIsHarmless() throws Exception {
    StringTag a = new StringTag("a");

    XPull.parse(open("<!DOCTYPE d><d><a>text</a></d>"), new Tag<?>[] {a});

    assertThat(a.val()).isEqualTo("text");
  }

  @Test
  void hardenSwitchesOffDoctypeProcessingValidationAndNamespaces() {
    List<String> calls = new ArrayList<String>();
    XmlPullParser parser =
        (XmlPullParser)
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {XmlPullParser.class},
                (proxy, method, args) -> {
                  if (method.getName().equals("setFeature")) {
                    calls.add(args[0] + "=" + args[1]);
                  }
                  return null;
                });

    SafeParsers.harden(parser);

    assertThat(calls)
        .containsExactlyInAnyOrder(
            XmlPullParser.FEATURE_PROCESS_DOCDECL + "=false",
            XmlPullParser.FEATURE_VALIDATION + "=false",
            XmlPullParser.FEATURE_PROCESS_NAMESPACES + "=false");
  }

  @Test
  void hardenIgnoresFeaturesTheParserDoesNotSupport() throws Exception {
    XmlPullParser parser = org.xmlpull.v1.XmlPullParserFactory.newInstance().newPullParser();

    SafeParsers.harden(parser);

    assertThat(parser.getFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL)).isFalse();
  }

  private static XmlPullParser open(String xml) throws Exception {
    XmlPullParser parser = SafeParsers.newParser(new StringReader(xml));
    parser.nextTag();
    return parser;
  }
}

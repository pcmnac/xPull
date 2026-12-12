package io.github.pcmnac.xpull;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.pcmnac.xpull.test.Samples;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

/** The two sample documents of the original demo app: a Maven settings file and an RSS feed. */
class SamplesTest {

  private static XmlPullParser open(String resource) throws Exception {
    InputStream in = SamplesTest.class.getResourceAsStream("/samples/" + resource);
    return SafeParsers.newParser(in, null);
  }

  @Test
  void readsAMavenSettingsFile() throws Exception {
    Tag<String> offline = Tag.text("offline").required();

    Result r = XPull.parse(open("settings.xml"), offline, Samples.SERVERS, Samples.MIRRORS);

    assertThat(r.get(offline)).isEqualTo("false");
    assertThat(r.get(Samples.SERVERS))
        .extracting(Samples.Server::id)
        .containsExactly("internal-releases", "internal-snapshots");
    assertThat(r.get(Samples.MIRRORS)).hasSize(2);
    assertThat(r.get(Samples.MIRRORS).get(0).url()).isEqualTo("https://mirror.example.org/maven2");
    assertThat(r.get(Samples.MIRRORS).get(1).name()).isNull();
  }

  @Test
  void readsTheItemsOfAnRssFeed() throws Exception {
    Result r = XPull.parse(open("feed.xml"), Samples.ITEMS);

    assertThat(r.get(Samples.ITEMS))
        .extracting(Samples.Item::title)
        .containsExactly("First", "Second");
    assertThat(r.get(Samples.ITEMS).get(0).description()).isEqualTo("Hello & welcome");
  }
}

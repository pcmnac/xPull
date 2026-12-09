package com.google.code.xpull;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.code.xpull.parser.ListTagParser;
import com.google.code.xpull.parser.StringTagParser;
import com.google.code.xpull.tag.ListTag;
import com.google.code.xpull.test.maven.Mirror;
import com.google.code.xpull.test.maven.MirrorTagParser;
import com.google.code.xpull.test.maven.Server;
import com.google.code.xpull.test.maven.ServerTagParser;
import com.google.code.xpull.test.rss.Item;
import com.google.code.xpull.test.rss.ItemTagParser;
import com.google.code.xpull.util.SafeParsers;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.xmlpull.v1.XmlPullParser;

/** The two sample documents of the original demo app: a Maven settings file and an RSS feed. */
class SamplesTest {

  private static XmlPullParser open(String resource) throws Exception {
    InputStream in = SamplesTest.class.getResourceAsStream("/samples/" + resource);
    XmlPullParser parser = SafeParsers.newParser(in, null);
    parser.nextTag();
    return parser;
  }

  @Test
  void readsAMavenSettingsFile() throws Exception {
    Tag<String> offline = new Tag<String>("offline", new StringTagParser(), true);
    ListTag<Server> servers =
        new ListTag<Server>(new Tag<Server>("server", new ServerTagParser()), true);
    ListTag<Mirror> mirrors = new ListTag<Mirror>(new Tag<Mirror>("mirror", new MirrorTagParser()));

    XPull.parse(open("settings.xml"), new Tag<?>[] {offline, servers, mirrors});

    assertThat(offline.val()).isEqualTo("false");
    assertThat(servers.val())
        .extracting(Server::getId)
        .containsExactly("internal-releases", "internal-snapshots");
    assertThat(mirrors.val()).hasSize(2);
    assertThat(mirrors.val().get(0).getUrl()).isEqualTo("https://mirror.example.org/maven2");
    assertThat(mirrors.val().get(1).getName()).isNull();
  }

  @Test
  void readsTheItemsOfAnRssFeed() throws Exception {
    XmlPullParser parser = open("feed.xml");

    List<Item> items = new ListTagParser<Item>("item", new ItemTagParser()).parse(parser);

    assertThat(items).extracting(Item::getTitle).containsExactly("First", "Second");
    assertThat(items.get(0).getDescription()).isEqualTo("Hello & welcome");
  }
}

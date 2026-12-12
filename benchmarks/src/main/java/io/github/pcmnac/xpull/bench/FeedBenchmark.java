package io.github.pcmnac.xpull.bench;

import io.github.pcmnac.xpull.Result;
import io.github.pcmnac.xpull.SafeParsers;
import io.github.pcmnac.xpull.Tag;
import io.github.pcmnac.xpull.XPull;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.xmlpull.v1.XmlPullParser;

/** Reads the same feed with a hand-written XmlPullParser loop and with xPull. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class FeedBenchmark {

  @Param({"10", "1000"})
  public int items;

  private String xml;

  private static final Tag<String> TITLE = Tag.text("title");

  @Setup
  public void setup() {
    StringBuilder sb = new StringBuilder("<rss><channel><title>feed</title>");
    for (int i = 0; i < items; i++) {
      sb.append("<item><title>item ")
          .append(i)
          .append("</title><link>http://example.com/")
          .append(i)
          .append("</link><description>some text &amp; more</description></item>");
    }
    xml = sb.append("</channel></rss>").toString();
  }

  /** The loop xPull replaces. */
  @Benchmark
  public List<String> rawLoop() throws Exception {
    XmlPullParser p = SafeParsers.newParser(new StringReader(xml));
    List<String> titles = new ArrayList<>();
    int depth = 0;
    while (p.next() != XmlPullParser.END_DOCUMENT) {
      int type = p.getEventType();
      if (type == XmlPullParser.START_TAG) {
        depth++;
        if (depth == 3 && "title".equals(p.getName())) {
          titles.add(p.nextText());
          depth--;
        }
      } else if (type == XmlPullParser.END_TAG) {
        depth--;
      }
    }
    return titles;
  }

  /** Declarative: one tag per item, a nested parse for its title. */
  @Benchmark
  public List<String> xpull() throws Exception {
    XmlPullParser p = SafeParsers.newParser(new StringReader(xml));
    p.nextTag();
    Tag<List<String>> all = Tag.list(Tag.of("channel/item", q -> XPull.parse(q, TITLE).get(TITLE)));
    Result r = XPull.parse(p, all);
    return r.get(all);
  }

  /** Parsing only, no extraction: the cost of the parser itself. */
  @Benchmark
  public int parserOnly() throws Exception {
    XmlPullParser p = SafeParsers.newParser(new StringReader(xml));
    int n = 0;
    while (p.next() != XmlPullParser.END_DOCUMENT) {
      n++;
    }
    return n;
  }
}

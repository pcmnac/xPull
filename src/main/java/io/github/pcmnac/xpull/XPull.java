package io.github.pcmnac.xpull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * Reads the children of an element into typed values, driven by the {@link Tag}s you declare.
 *
 * <pre>{@code
 * Tag<String> name = Tag.text("name").required();
 * Tag<List<Book>> books = Tag.list(Tag.of("book", BookReader::read));
 *
 * Result r = XPull.parse(SafeParsers.newParser(reader), name, books);
 * String n = r.get(name);
 * }</pre>
 *
 * <p>The document is read once, forward, with the memory of the parser (streaming). Elements that
 * match no declared tag are skipped with all their content.
 */
public final class XPull {

  private XPull() {}

  /**
   * Reads the element the parser is on, matching its children with {@code tags} in any order. If
   * the parser has not started yet it is moved to the root element first. When this returns, the
   * parser is on the end tag of that element.
   *
   * @throws XPullException a required tag is missing or a value is invalid
   * @throws XmlPullParserException the XML is malformed or truncated
   */
  public static Result parse(XmlPullParser parser, Tag<?>... tags)
      throws XmlPullParserException, IOException {
    return parse(parser, Order.ANY, tags);
  }

  /** Like {@link #parse(XmlPullParser, Tag...)}, with the matching {@link Order} chosen. */
  public static Result parse(XmlPullParser parser, Order order, Tag<?>... tags)
      throws XmlPullParserException, IOException {
    Objects.requireNonNull(parser, "parser");
    Objects.requireNonNull(order, "order");
    Objects.requireNonNull(tags, "tags");

    Level root = Level.build(tags);

    if (parser.getEventType() == XmlPullParser.START_DOCUMENT) {
      parser.nextTag();
    }
    if (parser.getEventType() != XmlPullParser.START_TAG) {
      throw new XPullException("START TAG expected", parser, null);
    }
    String element = parser.getName();

    Map<Tag<?>, Object> values = new IdentityHashMap<>();
    read(parser, order, root, values);

    for (Tag<?> tag : tags) {
      if (tag.isRequired() && !values.containsKey(tag)) {
        throw new XPullException(
            "Missing required tag: " + tag.path() + " in <" + element + ">", parser, null);
      }
    }
    return new Result(values);
  }

  /** Reads the children of the element the parser is on, up to its end tag. */
  private static void read(
      XmlPullParser parser, Order order, Level level, Map<Tag<?>, Object> values)
      throws XmlPullParserException, IOException {
    int depth = parser.getDepth();
    int from = 0;

    while (true) {
      int event = parser.next();
      if (event == XmlPullParser.END_TAG && parser.getDepth() == depth) {
        return;
      }
      if (event == XmlPullParser.END_DOCUMENT) {
        throw new XPullException("Unexpected end of document", parser, null);
      }
      if (event != XmlPullParser.START_TAG) {
        continue;
      }

      int index = level.find(order, from, parser);
      if (index < 0) {
        skip(parser);
        continue;
      }

      Slot slot = level.slots.get(index);
      if (slot.leaf == null) {
        read(parser, order, slot.child, values);
      } else {
        readLeaf(parser, slot.leaf, values);
      }
      if (order == Order.SEQUENCE) {
        from = slot.leaf != null && !slot.leaf.isList() ? index + 1 : index;
      }
    }
  }

  private static void readLeaf(XmlPullParser parser, Tag<?> tag, Map<Tag<?>, Object> values)
      throws XmlPullParserException, IOException {
    int depth = parser.getDepth();
    Object value = tag.parser().parse(parser);
    if (parser.getEventType() != XmlPullParser.END_TAG || parser.getDepth() != depth) {
      throw new XPullException(
          "The parser of " + tag + " must stop on the end tag of its element", parser, null);
    }
    if (tag.isList()) {
      @SuppressWarnings("unchecked")
      List<Object> items = (List<Object>) values.computeIfAbsent(tag, t -> new ArrayList<>());
      items.add(value);
    } else {
      values.put(tag, value);
    }
  }

  /** Moves from a start tag to its end tag, passing over everything inside. */
  private static void skip(XmlPullParser parser) throws XmlPullParserException, IOException {
    int depth = parser.getDepth();
    while (!(parser.next() == XmlPullParser.END_TAG && parser.getDepth() == depth)) {
      if (parser.getEventType() == XmlPullParser.END_DOCUMENT) {
        throw new XPullException("Unexpected end of document", parser, null);
      }
    }
  }

  /** The tags of one level of the document: leaves, and wrappers that lead to deeper tags. */
  private static final class Level {
    final List<Slot> slots = new ArrayList<>();

    static Level build(Tag<?>... tags) {
      Map<String, List<Decl>> byName = new LinkedHashMap<>();
      for (Tag<?> tag : tags) {
        Objects.requireNonNull(tag, "tag");
        String[] segments = tag.path().split("/");
        byName
            .computeIfAbsent(key(tag, segments, 0), k -> new ArrayList<>())
            .add(new Decl(tag, segments, 0));
      }
      return fromGroups(byName);
    }

    private static Level fromGroups(Map<String, List<Decl>> groups) {
      Level level = new Level();
      for (List<Decl> group : groups.values()) {
        Decl first = group.get(0);
        String name = first.segments[first.at];
        boolean leaf = first.at == first.segments.length - 1;
        String namespace = leaf ? first.tag.namespace() : null;
        if (leaf) {
          if (group.size() > 1) {
            throw new IllegalArgumentException("tag declared twice: " + first.tag);
          }
          level.slots.add(new Slot(name, namespace, first.tag, null, first.tag.isRequired()));
        } else {
          Map<String, List<Decl>> deeper = new LinkedHashMap<>();
          boolean required = false;
          for (Decl d : group) {
            if (d.at == d.segments.length - 1) {
              throw new IllegalArgumentException(
                  "<" + name + "> is both a tag and the start of a path: " + d.tag);
            }
            required |= d.tag.isRequired();
            Decl next = new Decl(d.tag, d.segments, d.at + 1);
            deeper
                .computeIfAbsent(key(d.tag, d.segments, d.at + 1), k -> new ArrayList<>())
                .add(next);
          }
          level.slots.add(new Slot(name, namespace, null, fromGroups(deeper), required));
        }
      }
      return level;
    }

    /** Slots are grouped by segment name, plus the namespace for the last segment of a path. */
    private static String key(Tag<?> tag, String[] segments, int at) {
      boolean last = at == segments.length - 1;
      return (last && tag.namespace() != null ? tag.namespace() : "") + "|" + segments[at];
    }

    /** The index of the slot for the element the parser is on, or -1. */
    int find(Order order, int from, XmlPullParser parser) {
      int end = slots.size() - 1;
      if (order == Order.SEQUENCE) {
        for (int i = from; i < slots.size(); i++) {
          if (slots.get(i).required) {
            end = i;
            break;
          }
        }
      } else {
        from = 0;
      }
      for (int i = from; i <= end; i++) {
        if (slots.get(i).matches(parser)) {
          return i;
        }
      }
      return -1;
    }
  }

  private record Decl(Tag<?> tag, String[] segments, int at) {}

  private static final class Slot {
    final String name;
    final String namespace;
    final Tag<?> leaf;
    final Level child;
    final boolean required;

    Slot(String name, String namespace, Tag<?> leaf, Level child, boolean required) {
      this.name = name;
      this.namespace = namespace;
      this.leaf = leaf;
      this.child = child;
      this.required = required;
    }

    boolean matches(XmlPullParser parser) {
      return name.equals(parser.getName())
          && (namespace == null || namespace.equals(parser.getNamespace()));
    }
  }
}

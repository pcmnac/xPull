package io.github.pcmnac.xpull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.xmlpull.v1.XmlPullParser;

/**
 * The declaration of an element you expect: its name (or a path of names), how to turn it into a
 * value, and whether it is required. A tag is immutable and holds no result, so declare tags once
 * (as {@code static final} constants) and reuse them for every document and from any thread. The
 * values come back in a {@link Result}.
 *
 * <pre>{@code
 * static final Tag<String> TITLE = Tag.text("title").required();
 * static final Tag<Integer> YEAR = Tag.integer("year");
 * static final Tag<List<Book>> BOOKS = Tag.list(Tag.of("shelf/book", BookParser::parse));
 * }</pre>
 *
 * <p>A name with slashes, such as {@code "servers/server"}, is a path of direct children: the
 * wrappers are entered and everything else is skipped.
 *
 * @param <T> the type of the value
 */
public final class Tag<T> {

  private final String path;
  private final String namespace;
  private final TagParser<?> parser;
  private final boolean required;
  private final boolean list;

  private Tag(String path, String namespace, TagParser<?> parser, boolean required, boolean list) {
    this.path = path;
    this.namespace = namespace;
    this.parser = parser;
    this.required = required;
    this.list = list;
  }

  /** A tag whose element is turned into a value by {@code parser}. */
  public static <T> Tag<T> of(String path, TagParser<T> parser) {
    Objects.requireNonNull(parser, "parser");
    validate(path);
    return new Tag<>(path, null, parser, false, false);
  }

  /** Every matching element becomes one item of the list. Required means at least one. */
  public static <E> Tag<List<E>> list(Tag<E> element) {
    Objects.requireNonNull(element, "element");
    if (element.list) {
      throw new IllegalArgumentException("already a list: " + element);
    }
    return new Tag<>(element.path, element.namespace, element.parser, element.required, true);
  }

  /** The text of the element, as it is in the document. */
  public static Tag<String> text(String path) {
    return of(path, XmlPullParser::nextText);
  }

  /** The text of the element as an {@code int}; surrounding whitespace is ignored. */
  public static Tag<Integer> integer(String path) {
    return of(path, p -> Values.integer(p, p.nextText(), "<" + path + ">"));
  }

  /** The text of the element as a {@code long}; surrounding whitespace is ignored. */
  public static Tag<Long> longValue(String path) {
    return of(path, p -> Values.longValue(p, p.nextText(), "<" + path + ">"));
  }

  /** {@code true}, {@code 1} and {@code on} (case-insensitive) are true; anything else is false. */
  public static Tag<Boolean> bool(String path) {
    return of(path, p -> Values.bool(p.nextText()));
  }

  /** A date written as {@code yyyy-MM-dd}. */
  public static Tag<Date> date(String path) {
    return date(path, "yyyy-MM-dd");
  }

  /**
   * A date in the given {@link java.text.SimpleDateFormat} pattern. Parsing is strict (a day 30 of
   * February is an error) and does not depend on the default locale.
   */
  public static Tag<Date> date(String path, String pattern) {
    Objects.requireNonNull(pattern, "pattern");
    return of(path, p -> Values.date(p, p.nextText(), pattern, "<" + path + ">"));
  }

  /** An ISO-8601 instant such as {@code 2013-09-30T10:15:30Z}. */
  public static Tag<Instant> instant(String path) {
    return of(path, p -> Values.instant(p, p.nextText(), "<" + path + ">"));
  }

  /** An ISO-8601 local date such as {@code 2013-09-30}. */
  public static Tag<LocalDate> localDate(String path) {
    return of(path, p -> Values.localDate(p, p.nextText(), "<" + path + ">"));
  }

  /** The same tag, required: a document without it fails with an {@link XPullException}. */
  public Tag<T> required() {
    return new Tag<>(path, namespace, parser, true, list);
  }

  /**
   * The same tag, matching only elements in this namespace URI. For a path, it applies to the last
   * element (the wrappers match by name in any namespace). The parser must have namespace
   * processing on (see {@link SafeParsers#newParser(java.io.Reader, boolean)}). Without a namespace
   * a tag matches by name in any namespace.
   */
  public Tag<T> inNamespace(String namespaceUri) {
    return new Tag<>(
        path, Objects.requireNonNull(namespaceUri, "namespaceUri"), parser, required, list);
  }

  /** The name, or the slash-separated path of names. */
  public String path() {
    return path;
  }

  /** The namespace URI the tag is restricted to, or {@code null}. */
  public String namespace() {
    return namespace;
  }

  /** Whether the document must contain the tag. */
  public boolean isRequired() {
    return required;
  }

  /** Whether the tag collects every matching element into a list. */
  public boolean isList() {
    return list;
  }

  TagParser<?> parser() {
    return parser;
  }

  private static void validate(String path) {
    Objects.requireNonNull(path, "path");
    for (String segment : path.split("/", -1)) {
      if (segment.isEmpty() || !segment.equals(segment.trim())) {
        throw new IllegalArgumentException("invalid tag name or path: '" + path + "'");
      }
    }
  }

  /**
   * The tag with a suffix for its cardinality: none for exactly one, a question mark for optional,
   * an asterisk for a list, a plus sign for a required list.
   */
  @Override
  public String toString() {
    String suffix = list ? (required ? "+" : "*") : (required ? "" : "?");
    return "<" + path + suffix + "/>";
  }
}

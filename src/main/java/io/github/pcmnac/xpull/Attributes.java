package io.github.pcmnac.xpull;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * Reads the attributes of the element the parser is on (call these from a {@link TagParser}, before
 * reading the content). Attributes are matched by name without a namespace.
 */
public final class Attributes {

  private Attributes() {}

  /** The attribute, or {@code null} when it is absent. */
  public static String get(XmlPullParser parser, String name) {
    return parser.getAttributeValue(null, name);
  }

  /** The attribute; a missing one is an {@link XPullException}. */
  public static String require(XmlPullParser parser, String name) throws XmlPullParserException {
    String value = get(parser, name);
    if (value == null) {
      throw new XPullException(
          "Missing attribute '" + name + "' in <" + parser.getName() + ">", parser, null);
    }
    return value;
  }

  /**
   * The attribute as an {@code Integer}, or {@code null} when absent; a bad number is an {@link
   * XPullException}.
   */
  public static Integer getInt(XmlPullParser parser, String name) throws XmlPullParserException {
    String value = get(parser, name);
    return value == null ? null : Values.integer(parser, value, where(parser, name));
  }

  /** The attribute as an {@code int}; a missing or bad one is an {@link XPullException}. */
  public static int requireInt(XmlPullParser parser, String name) throws XmlPullParserException {
    return Values.integer(parser, require(parser, name), where(parser, name));
  }

  /** The attribute as a {@code Long}, or {@code null} when absent. */
  public static Long getLong(XmlPullParser parser, String name) throws XmlPullParserException {
    String value = get(parser, name);
    return value == null ? null : Values.longValue(parser, value, where(parser, name));
  }

  /**
   * The attribute as a boolean ({@code true}, {@code 1}, {@code on}), or {@code null} when absent.
   */
  public static Boolean getBoolean(XmlPullParser parser, String name) {
    String value = get(parser, name);
    return value == null ? null : Values.bool(value);
  }

  private static String where(XmlPullParser parser, String name) {
    return "attribute '" + name + "' of <" + parser.getName() + ">";
  }
}

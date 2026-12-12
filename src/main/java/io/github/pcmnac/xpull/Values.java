package io.github.pcmnac.xpull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/** Conversions of text to values, shared by the tags and by {@link Attributes}. */
final class Values {

  private Values() {}

  static int integer(XmlPullParser parser, String text, String what) throws XmlPullParserException {
    try {
      return Integer.parseInt(text.trim());
    } catch (NumberFormatException e) {
      throw new XPullException("Invalid integer in " + what + ": '" + text + "'", parser, e);
    }
  }

  static long longValue(XmlPullParser parser, String text, String what)
      throws XmlPullParserException {
    try {
      return Long.parseLong(text.trim());
    } catch (NumberFormatException e) {
      throw new XPullException("Invalid long in " + what + ": '" + text + "'", parser, e);
    }
  }

  /** {@code true}, {@code 1} and {@code on} (case-insensitive) are true; anything else is false. */
  static boolean bool(String text) {
    String t = text == null ? "" : text.trim();
    return t.equalsIgnoreCase("true") || t.equals("1") || t.equalsIgnoreCase("on");
  }

  static Date date(XmlPullParser parser, String text, String pattern, String what)
      throws XmlPullParserException {
    SimpleDateFormat format = new SimpleDateFormat(pattern, java.util.Locale.ROOT);
    format.setLenient(false);
    try {
      return format.parse(text.trim());
    } catch (ParseException e) {
      throw new XPullException(
          "Invalid date in " + what + ": '" + text + "' (expected " + pattern + ")", parser, e);
    }
  }

  static Instant instant(XmlPullParser parser, String text, String what)
      throws XmlPullParserException {
    try {
      return Instant.parse(text.trim());
    } catch (DateTimeParseException e) {
      throw new XPullException("Invalid instant in " + what + ": '" + text + "'", parser, e);
    }
  }

  static LocalDate localDate(XmlPullParser parser, String text, String what)
      throws XmlPullParserException {
    try {
      return LocalDate.parse(text.trim());
    } catch (DateTimeParseException e) {
      throw new XPullException("Invalid date in " + what + ": '" + text + "'", parser, e);
    }
  }
}

package com.google.code.xpull.util;

import java.io.InputStream;
import java.io.Reader;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Creates and configures {@link XmlPullParser}s for untrusted XML.
 *
 * <p>xPull itself never creates a parser: it works on the one you pass in. These helpers are the
 * recommended way to get one. They turn off DOCTYPE processing ({@link
 * XmlPullParser#FEATURE_PROCESS_DOCDECL}) and validation, so a document cannot define entities, and
 * an {@code &xxe;} style reference to an external entity is reported as an error instead of being
 * resolved. Namespace processing is left off, as xPull matches plain tag names.
 */
public final class SafeParsers {

  private SafeParsers() {}

  /** Creates a hardened parser reading from {@code in}; {@code encoding} may be {@code null}. */
  public static XmlPullParser newParser(InputStream in, String encoding)
      throws XmlPullParserException {
    XmlPullParser parser = newParser();
    parser.setInput(in, encoding);
    return parser;
  }

  /** Creates a hardened parser reading from {@code in}. */
  public static XmlPullParser newParser(Reader in) throws XmlPullParserException {
    XmlPullParser parser = newParser();
    parser.setInput(in);
    return parser;
  }

  /**
   * Turns off DOCTYPE processing and validation on a parser you created yourself (for example
   * Android's {@code Xml.newPullParser()}). Call it before {@code setInput}. Features that the
   * implementation does not support are ignored: they are already off by default in the usual
   * implementations.
   */
  public static void harden(XmlPullParser parser) {
    disable(parser, XmlPullParser.FEATURE_PROCESS_DOCDECL);
    disable(parser, XmlPullParser.FEATURE_VALIDATION);
    disable(parser, XmlPullParser.FEATURE_PROCESS_NAMESPACES);
  }

  private static XmlPullParser newParser() throws XmlPullParserException {
    XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
    factory.setNamespaceAware(false);
    factory.setValidating(false);
    XmlPullParser parser = factory.newPullParser();
    harden(parser);
    return parser;
  }

  private static void disable(XmlPullParser parser, String feature) {
    try {
      parser.setFeature(feature, false);
    } catch (XmlPullParserException e) {
      // The implementation does not support the feature, so it is not active either.
    }
  }
}

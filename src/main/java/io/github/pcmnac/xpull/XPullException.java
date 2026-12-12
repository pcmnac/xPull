package io.github.pcmnac.xpull;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * The document is well-formed XML but does not match what was declared: a required tag is missing,
 * a number is not a number, an attribute is absent. It is an {@link XmlPullParserException}, so one
 * {@code catch} covers both malformed XML and a document that does not fit, and the message carries
 * the position in the document.
 */
public final class XPullException extends XmlPullParserException {

  private static final long serialVersionUID = 1L;

  private final int line;
  private final int column;

  /** The position is read from {@code parser}; {@code cause} may be {@code null}. */
  public XPullException(String message, XmlPullParser parser, Throwable cause) {
    super(withPosition(message, parser));
    this.line = parser == null ? -1 : parser.getLineNumber();
    this.column = parser == null ? -1 : parser.getColumnNumber();
    if (cause != null) {
      initCause(cause);
    }
  }

  private static String withPosition(String message, XmlPullParser parser) {
    if (parser == null) {
      return message;
    }
    return message
        + " (line "
        + parser.getLineNumber()
        + ", column "
        + parser.getColumnNumber()
        + ")";
  }

  /** The line where the problem was found, starting at 1; -1 when unknown. */
  @Override
  public int getLineNumber() {
    return line;
  }

  /** The column where the problem was found; -1 when unknown. */
  @Override
  public int getColumnNumber() {
    return column;
  }
}

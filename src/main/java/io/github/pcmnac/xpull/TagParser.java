package io.github.pcmnac.xpull;

import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * Turns one element into a value.
 *
 * <p>The parser is on the element's {@code START_TAG} when this is called and must be on the
 * matching {@code END_TAG} when it returns. {@link XmlPullParser#nextText()} does exactly that for
 * text elements, and {@link XPull#parse(XmlPullParser, Tag...)} does it for elements with children.
 * Attributes are read from the parser at the start tag (see {@link Attributes}).
 *
 * @param <T> the type of the value
 */
@FunctionalInterface
public interface TagParser<T> {
  T parse(XmlPullParser parser) throws XmlPullParserException, IOException;
}

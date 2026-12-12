# Android

xPull started as an Android library, and Android is where `XmlPullParser` is part of the platform.

```groovy
dependencies {
    implementation 'io.github.pcmnac:xpull:0.2.0'
}
```

The library needs nothing else: Android provides `org.xmlpull.v1`. Create the parser with Android's factory and harden it before
`setInput` if the XML is not yours:

```java
XmlPullParser parser = Xml.newPullParser();
SafeParsers.harden(parser);      // DOCTYPE processing and validation off
parser.setInput(inputStream, null);
Result r = XPull.parse(parser, TAGS);
```

Or let `SafeParsers.newParser(inputStream, null)` create one through `XmlPullParserFactory`.

## Notes

- **Java version.** xPull is compiled for Java 17. Use a recent Android Gradle Plugin (8 or newer), which desugars what the app targets.
- **`java.time`.** `Tag.localDate` and `Tag.instant` use `java.time`. On API levels below 26 enable core library desugaring, or
  use `Tag.date` or your own `TagParser`.
- **Obfuscation.** There is no reflection, so no keep rules are needed.
- **Main thread.** Parsing is synchronous; read big documents off the main thread.

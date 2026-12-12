# Comparison

xPull is a small helper for one job: **pull the values you care about out of an XML document, in a streaming way, with little code**,
where an `XmlPullParser` is what you have. It is the right tool in some places and the wrong one in others.

## Short answer

| You have | Use |
|---|---|
| An Android app reading RSS, a settings file, an API answer in XML | **xPull** (or the raw `XmlPullParser` loop) |
| A JVM app, a handful of values from a large document, no mapping needed | **xPull** with kxml2, or StAX directly |
| A JVM app that maps XML to a class model, with a schema | **JAXB** (Jakarta XML Binding) or **Jackson XML** |
| Queries such as "all `price` under `//book[@lang='en']`" | **DOM + XPath** (a document that fits in memory) |
| Very large documents, event-driven processing, no state to declare | **SAX** or **StAX** |

## Against each alternative

**A hand-written `XmlPullParser` loop.** It is what xPull replaces. The loop is short for one tag and grows quickly with nesting,
optional elements, required checks and error positions; each copy of it is a place for a bug (forgetting to consume an end tag,
reading text of an element with children, losing depth). xPull gives those once. If you read two or three fields from one flat
element, the raw loop is fine.

**StAX (`javax.xml.stream`).** The same pull model, built into the JDK, but **not available on Android**. If you only run on the JVM,
StAX is a fine foundation; xPull's value there is the declarative layer, and it needs an `XmlPullParser` implementation (kxml2) in
the classpath. xPull does not wrap StAX.

**SAX.** Push-style callbacks and your own state machine. More powerful, more code. Use it when you need to handle every event.

**DOM and XPath.** Loads the whole document; very convenient for queries and for small documents. xPull keeps memory flat but has no
query language: you declare the shape you want, with paths for nesting.

**JAXB and Jackson XML.** Map XML to classes (with annotations or a schema). Much more than xPull, with the cost of reflection, a
heavier dependency and, on Android, size and compatibility problems. xPull does no mapping: you write the small function that builds
your object, in plain Java.

## What xPull does not try to be

- An object mapper or a validator (no schema support).
- An XPath engine (paths are direct-child paths only: no predicates, no wildcards, no `//`).
- A writer: it only reads.

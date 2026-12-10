# 0003. The library never creates a parser; `SafeParsers` for untrusted XML

- Status: Accepted
- Date: 2026-12-09

## Context

xPull reads from an `XmlPullParser` that the caller passes in, so it has no parser to harden. The old demo app created
parsers with Android's `Xml.newPullParser()` with default settings, which is unsafe for untrusted XML (XXE).

## Decision

- Keep the design: `XPull.parse` works on the caller's parser, and the library does not create one.
- Add `SafeParsers`: `newParser(Reader)` and `newParser(InputStream, encoding)` create a parser with DOCTYPE processing,
  validation and namespace processing turned off; `harden(parser)` applies the same to a parser the caller made (before `setInput`).
- `XxeTest` shows, with kxml2, that an external entity is not resolved and internal entities are not expanded.
- The README states the limits: this depends on the parser implementation, and tag values are read fully into memory.

## Consequences

- Callers with untrusted XML must use `SafeParsers` or harden their own parser.
- With another XmlPullParser implementation the XXE test does not prove anything; check what it does with a DOCTYPE.

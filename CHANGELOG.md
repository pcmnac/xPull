# Changelog

All notable changes. The format follows [Keep a Changelog](https://keepachangelog.com/); versions follow
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.0] - 2026-12-12

First release on Maven Central. From here on the public API follows Semantic Versioning.

### Changed

- **Breaking, a redesigned API** ([ADR 0005](docs/adr/0005-redesigned-api-immutable-tags-and-result.md), [migration notes](docs/migration.md)):
  immutable `Tag`s with factory methods, a typed `Result`, a `TagParser` functional interface, `Order.ANY` (default) and `Order.SEQUENCE`,
  matching by direct child with explicit paths (`"servers/server"`), strict dates, whitespace-tolerant numbers.
- **Breaking, new coordinates and package:** `io.github.pcmnac:xpull`, `io.github.pcmnac.xpull` (was `com.github.pcmnac` and `com.google.code.xpull`).
- Java 17 (was 21); CI runs 17 and 21.
- `XPullException` (an `XmlPullParserException`) reports a missing required tag or a bad value with the line and column.

### Added

- `Attributes` helpers, `Tag.inNamespace` and namespace-aware `SafeParsers` overloads, `Tag.localDate` and `Tag.instant`.
- `XPull.parse` moves to the root element when the parser has not started.
- Quality gates: JaCoCo coverage check in `verify` (95% lines, 90% branches), jqwik property tests, PIT mutation testing (profile
  `mutation`, weekly workflow, threshold 85%) and JMH benchmarks in `benchmarks/`.
- A documentation site (concepts, recipes, API, Android, architecture, comparison, security, FAQ) with generated `llms.txt`/`llms-full.txt`,
  an agent skill and Copilot instructions ([ADR 0007](docs/adr/0007-documentation-site-and-ai-files.md)).

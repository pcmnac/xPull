# AGENTS.md

`xPull`: a small Java 21 library over the `org.xmlpull.v1` XmlPullParser API. You declare the tags you expect, in order, mark some
as required, and `XPull.parse` turns each into a typed value. Not published to Maven Central; coordinates `com.github.pcmnac:xpull`.

## Layout

- `src/main/java/com/google/code/xpull/`: `XPull` (engine), `Tag`, `ITag`, `ITagParser`, `ITagHandler`;
  `parser/` (`*TagParser`), `tag/` (`*Tag` conveniences), `util/` (`SafeParsers`, `ParsingUtils`).
- `src/test/java/.../`: JUnit 5 + AssertJ tests (`XPullTest`, `TagParsersTest`, `XxeTest`, `SamplesTest`, `ReadmeExampleTest`);
  `test/rss` and `test/maven` are fixtures; `src/test/resources/samples/` has sample XML.
- `config/spotbugs-exclude.xml`: SpotBugs exclusions.
- `.mvn/wrapper/`: Maven wrapper (distribution and jar pinned by SHA-256).
- `.github/workflows/`: `ci.yml` (`./mvnw -B -ntp verify`, dependency review) and `codeql.yml`.
- `docs/adr/`: decision records.

## Commands

- `./mvnw -B -ntp verify`: enforcer, compile, tests, jar, Spotless check, SpotBugs. This is what CI runs; run it before a PR.
- `./mvnw spotless:apply`: format sources with google-java-format.
- `./mvnw -B -ntp install`: install into the local Maven repository.
- Always use `./mvnw`, not a system Maven.

## Conventions

- Every dependency and Maven plugin has an exact version, set in `pom.xml` properties; the enforcer bans dynamic versions and
  unpinned plugin versions. Java release 21, Maven >= 3.9.
- `xmlpull:xmlpull` is `provided` (Android supplies it); `kxml2` is test-only. Do not make either a compile dependency.
- Keep the public API and the `com.google.code.xpull` package names.
- The library never creates a parser; `SafeParsers` is the helper for hardened ones. `XxeTest` guards that behavior.
- `ReadmeExampleTest` holds the README example: change both together.
- Dependabot commits use the `⬆️` prefix. GitHub Actions are pinned by commit SHA with a `# vX.Y.Z` comment.

## Do not

- Do not use version ranges, `LATEST`, `RELEASE` or SNAPSHOT; do not loosen the enforcer rules.
- Do not commit jars, IDE files or other binaries; do not add Android-only APIs (`android.util.*`) to the library.
- Do not commit secrets or credentials (real or in test fixtures).
- Do not push to `main`; open a PR.

# AGENTS.md

`xPull`: a small Java 17+ library over the `org.xmlpull.v1` XmlPullParser API. You declare immutable `Tag`s (a name or a path, a
`TagParser`, required or not), `XPull.parse(parser, tags...)` reads the children of an element and returns a `Result`. Coordinates
`io.github.pcmnac:xpull`; to be released to Maven Central (see CONTRIBUTING.md).

## Layout

- `src/main/java/io/github/pcmnac/xpull/`: `XPull` (engine), `Tag` (immutable declaration and factories), `TagParser`, `Result`, `Order`,
  `Attributes`, `SafeParsers`, `XPullException`, `Values` (package-private conversions).
- `src/test/java/.../`: JUnit 5 + AssertJ tests (`XPullTest`, `TagValuesTest`, `AttributesTest`, `XxeTest`, `SamplesTest`,
  `ReadmeExampleTest`); `test/Samples.java` holds the fixtures; `src/test/resources/samples/` has sample XML.
- `.mvn/wrapper/`: Maven wrapper (distribution and jar pinned by SHA-256).
- `.github/workflows/`: `ci.yml` (`./mvnw -B -ntp verify` on Java 17 and 21, dependency review) and `codeql.yml`.
- `docs/`: the Zensical site (`mkdocs.yml`); code blocks in `docs/recipes.md` must equal the regions of `RecipesTest`
  (`python3 scripts/check-snippets.py --write`). `scripts/build-ai-files.py` generates llms.txt and friends at build time.
- `benchmarks/`: standalone JMH project (see its README); CI only compiles it. `-Pmutation` runs PIT (weekly in `mutation.yml`).
  JaCoCo gates `verify` at 95% lines / 90% branches; jqwik properties are in `XPullPropertiesTest`.
- `skills/xpull/SKILL.md`, `llms.txt`, `.github/copilot-instructions.md`: AI-facing summaries; keep them in step with the API.
- `docs/adr/`: decision records.

## Commands

- `./mvnw -B -ntp verify`: enforcer, compile, tests, jar, Spotless check, SpotBugs. This is what CI runs; run it before a PR.
- `./mvnw spotless:apply`: format sources with google-java-format.
- `./mvnw -B -ntp install`: install into the local Maven repository.
- Always use `./mvnw`, not a system Maven.

## Conventions

- Every dependency and Maven plugin has an exact version, set in `pom.xml` properties; the enforcer bans dynamic versions and
  unpinned plugin versions. Java release 17, Maven >= 3.9.
- `xmlpull:xmlpull` is `provided` (Android supplies it); `kxml2` is test-only. Do not make either a compile dependency.
- Keep the public API (`io.github.pcmnac.xpull`) stable; user-visible changes go in `CHANGELOG.md`. `Tag` stays immutable: no state in tags.
- The library never creates a parser on its own; `SafeParsers` is the helper for hardened ones. `XxeTest` guards that behavior.
- `ReadmeExampleTest` holds the README example: change both together.
- Dependabot commits use the `⬆️` prefix. GitHub Actions are pinned by commit SHA with a `# vX.Y.Z` comment.

## Do not

- Do not use version ranges, `LATEST`, `RELEASE` or SNAPSHOT; do not loosen the enforcer rules.
- Do not commit jars, IDE files or other binaries; do not add Android-only APIs (`android.util.*`) to the library.
- Do not commit secrets or credentials (real or in test fixtures).
- Do not push to `main`; open a PR.

## Commit messages and PR titles

Squash merges use the PR title. Style of the dsplay repositories: `<gitmoji> <type>(<scope>): <short imperative message>`, lowercase after
the colon, no trailing period; the scope is optional. Keep the `Co-Authored-By` line when an agent wrote the commit. Dependabot keeps `⬆️`.

| Gitmoji | Type            | Use for                                                            |
| ------- | --------------- | ------------------------------------------------------------------ |
| ✨      | `feat`          | new capability (`feat!` and a `BREAKING CHANGE:` line for a major) |
| 🐛      | `fix`           | bug fix                                                            |
| 📝      | `docs`          | documentation, ADRs, examples text                                 |
| ✅      | `test`          | tests only                                                         |
| ♻️      | `refactor`      | no behavior change                                                 |
| 👷      | `ci`            | workflows                                                          |
| ⬆️      | `chore(deps)`   | dependency updates                                                 |
| 🔧      | `chore`         | config, tooling, housekeeping                                      |
| 🔖      | `chore`         | release preparation                                                |
| 🔥      | `chore`         | removing code or files                                             |
| 🔒      | `fix(security)` | security fixes                                                     |

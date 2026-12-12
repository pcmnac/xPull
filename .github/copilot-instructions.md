# Copilot instructions for xPull

xPull reads XML declaratively on top of `XmlPullParser` (Android and JVM). Java 17, Maven wrapper, no runtime dependencies.

- Read `AGENTS.md` first: layout, commands and the rules CI enforces.
- Public API: `Tag`, `TagParser`, `XPull`, `Result`, `Order`, `Attributes`, `SafeParsers`, `XPullException` in `io.github.pcmnac.xpull`.
- Tags are immutable; values live in `Result`. Matching is direct-child only; paths go deeper.
- Dependency and plugin versions are exact (no ranges); the enforcer fails the build otherwise. Do not add runtime dependencies.
- Formatting: `./mvnw spotless:apply` (google-java-format). Run `./mvnw -B verify` before proposing a change.
- Docs code blocks must equal the regions of `RecipesTest`: run `python3 scripts/check-snippets.py --write` after editing them.
- Commits: gitmoji + conventional type.

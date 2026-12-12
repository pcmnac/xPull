# Architecture decision records

Short records of decisions that shape this repo. Format (MADR-lite): Title, Status, Context, Decision, Consequences.

To add one: copy the last file, use the next number (`NNNN-short-title.md`), set Status (`Proposed`, `Accepted`,
`Superseded by NNNN`), date it, and add it to the index below. Do not rewrite an accepted ADR; supersede it.

| ADR | Title | Status |
| --- | ----- | ------ |
| [0001](./0001-android-project-to-plain-maven-library.md) | From an Android Eclipse project to a plain Maven library | Accepted |
| [0002](./0002-maven-wrapper-exact-versions-and-enforcer.md) | Maven wrapper, exact versions and the enforcer | Accepted |
| [0003](./0003-library-never-creates-a-parser-safeparsers.md) | The library never creates a parser; `SafeParsers` for untrusted XML | Accepted |
| [0004](./0004-ci-and-security-scanning.md) | CI and security scanning | Accepted |
| [0005](./0005-redesigned-api-immutable-tags-and-result.md) | A redesigned API: immutable tags, a `Result`, explicit order and paths | Accepted |
| [0006](./0006-coordinates-java-17-and-maven-central.md) | Coordinates `io.github.pcmnac:xpull`, package, Java 17 | Accepted |
| [0007](./0007-documentation-site-and-ai-files.md) | Documentation site with generated AI files | Accepted |

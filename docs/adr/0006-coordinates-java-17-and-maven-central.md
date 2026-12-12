# 0006. Coordinates `io.github.pcmnac:xpull`, package `io.github.pcmnac.xpull`, Java 17

- Status: Accepted
- Date: 2026-12-12
- Supersedes the coordinates in: 0001; the Java 21 baseline in: 0002

## Context

The coordinates `com.github.pcmnac` are not a namespace Maven Central accepts, and the package `com.google.code.xpull` comes from the
Google Code host the project started on, which is gone and was never the author's domain. The build used Java 21, which excludes most
Android projects (they use at most Java 17 language features through desugaring).

## Decision

- groupId `io.github.pcmnac` (the namespace already verified for `perilaku`), artifactId `xpull`, package `io.github.pcmnac.xpull`.
- `maven.compiler.release` 17; CI runs 17 and 21.
- Release to Maven Central by tag, as in `perilaku` (see ADR 0007).

## Consequences

- Imports of the old package break; the project is 0.x and was never published, and the migration notes list the changes.
- Records and modern Java can be used in the library and tests.

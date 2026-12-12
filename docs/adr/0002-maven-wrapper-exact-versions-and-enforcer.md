# 0002. Maven wrapper, exact versions and the enforcer

- Status: Accepted (the Java 21 baseline is superseded by 0006)
- Date: 2026-12-09

## Context

The project had no build file, so no reproducible build, dependency policy or CI.

## Decision

- Maven wrapper; the distribution and the wrapper jar are verified by SHA-256. Java 21 (`maven.compiler.release`), Maven >= 3.9.
- Every dependency and plugin has an exact version, held in `pom.xml` properties; JUnit comes through its BOM.
- `maven-enforcer-plugin` enforces the Maven and Java versions, `requirePluginVersions` (no latest, release or snapshot),
  `banDynamicVersions` and dependency convergence.
- Spotless (google-java-format 2.0.0) and SpotBugs (effort Max, threshold Medium, `config/spotbugs-exclude.xml`) run in `verify`;
  the exclusions cover `EI_EXPOSE_REP*` for the intentional "caller passes its list / DateFormat" API.
- `project.build.outputTimestamp` is fixed for reproducible jars.
- Dependabot proposes Maven updates weekly with a 3-day cooldown (7 days for majors).

## Consequences

- Builds need only a JDK; the wrapper fetches Maven.
- `./mvnw verify` fails on unformatted code (use `./mvnw spotless:apply`) or on a new SpotBugs finding.

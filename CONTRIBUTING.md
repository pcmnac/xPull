# Contributing

## Setup

Requires JDK 21 or newer. Use the Maven wrapper (`./mvnw`); it downloads Maven and verifies its checksum.

## Check before a PR

```sh
./mvnw -B -ntp verify
```

Runs the enforcer rules, compiles, runs the tests, builds the jar, then Spotless and SpotBugs. CI runs the same command.
Run `./mvnw spotless:apply` to fix formatting.

## Flow

1. Branch from an up-to-date `main`.
2. Make the change, with a test when behavior changes. If you change the README example, update `ReadmeExampleTest` too.
3. Open a pull request to `main`. Do not push to `main` directly.

## Commits

Short, imperative messages; the history uses prefixes such as `build:`, `feat:`, `test:`, `ci:`, `docs:`. Dependabot uses `⬆️`.

## Dependencies

- Exact versions only, in `pom.xml` properties: no ranges, `LATEST`, `RELEASE` or SNAPSHOT. The enforcer fails the build otherwise.
- Do not commit jars or other binaries.
- GitHub Actions stay pinned by SHA.
- Never commit secrets or credentials, including in test fixtures.

## Security

Report vulnerabilities privately as described in [SECURITY.md](./SECURITY.md), not in public issues.

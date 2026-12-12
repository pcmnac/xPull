# Contributing

## Setup

Requires JDK 17 or newer (CI runs 17 and 21). Use the Maven wrapper (`./mvnw`); it downloads Maven and verifies its checksum.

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

Commit messages and PR titles (squash merges use the PR title) follow the style of the other repositories:
`<gitmoji> <type>(<scope>): <short imperative message>`, lowercase after the colon, no trailing period; the scope is optional.
See the table in [AGENTS.md](./AGENTS.md). Dependabot uses `⬆️`.

## Dependencies

- Exact versions only, in `pom.xml` properties: no ranges, `LATEST`, `RELEASE` or SNAPSHOT. The enforcer fails the build otherwise.
- Do not commit jars or other binaries.
- GitHub Actions stay pinned by SHA.
- Never commit secrets or credentials, including in test fixtures.

## Security

Report vulnerabilities privately as described in [SECURITY.md](./SECURITY.md), not in public issues.

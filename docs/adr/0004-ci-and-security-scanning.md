# 0004. CI and security scanning

- Status: Accepted
- Date: 2026-12-09

## Context

The repo had no CI. A public repo needs automated checks and visibility into vulnerable or tampered dependencies and workflows.

## Decision

- `ci.yml`: Temurin 21 and `./mvnw -B -ntp verify`; a dependency review job on pull requests. Permissions are read-only.
- `codeql.yml`: CodeQL for Java on pull requests and weekly.
- Every GitHub Action is pinned by commit SHA with a `# vX.Y.Z` comment; Dependabot bumps SHA and comment together.
- The README example is compiled and run by `ReadmeExampleTest`, so it cannot drift from the API.

## Consequences

- Action and dependency upgrades arrive as Dependabot PRs.
- CI runs on a plain JVM with kxml2, not on Android.

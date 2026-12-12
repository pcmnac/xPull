# Security

## What xPull does and does not do

xPull parses with the `XmlPullParser` you give it and never opens a network connection, a file or a class loader on its own. It runs
no code from the document. What a document can do to your application is decided by the **parser**, so xPull ships `SafeParsers` to
get one that is configured for untrusted input.

## XXE and entity expansion

An XML document can declare entities in a DOCTYPE. An *external* entity (`<!ENTITY xxe SYSTEM "file:///etc/passwd">`) makes a naive
parser read a file or call a URL; an *internal* entity that refers to other entities can expand to gigabytes ("billion laughs").

`SafeParsers.newParser(...)` creates a parser with DOCTYPE processing (`FEATURE_PROCESS_DOCDECL`) and validation off, and
`SafeParsers.harden(parser)` does the same to a parser you created (Android's `Xml.newPullParser()`), before `setInput`.
`XxeTest` shows, with kxml2, that an external entity is not resolved (the file content never appears) and that internal entities are
not expanded. This is a property of the parser implementation plus those features: **with another implementation, check what it
does with a DOCTYPE**.

## Size limits

Text values are read whole into memory (`nextText`), and a list holds every item you put in it. xPull does not limit the size of
the input: limit it where you read it (a maximum response size, a `LimitedInputStream`), and process items one by one (see
[Recipes](recipes.md#big-documents-without-keeping-the-items)) when the document can be large.

## Supply chain

Every dependency and Maven plugin has an exact version and the enforcer bans ranges. The Maven wrapper is verified by SHA-256.
Workflows are pinned by commit SHA with read-only permissions, CodeQL and dependency review run in CI, and releases carry a
checksum, an SBOM and a provenance attestation. See [ADR 0002](adr/0002-maven-wrapper-exact-versions-and-enforcer.md) and
[ADR 0004](adr/0004-ci-and-security-scanning.md).

## Reporting a vulnerability

Privately, through [GitHub security advisories](https://github.com/pcmnac/xPull/security/advisories/new). See
[SECURITY.md](https://github.com/pcmnac/xPull/blob/main/SECURITY.md).

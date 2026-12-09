# Security policy

## Reporting a vulnerability

Please report vulnerabilities privately through GitHub private vulnerability reporting:
<https://github.com/pcmnac/xPull/security/advisories/new>

Do not open a public issue for a security problem. You will get a reply as soon as the maintainer can look at it.

## Supported versions

Only the latest commit on the default branch receives fixes. No version has been released.

## Scope notes

- xPull works on the XmlPullParser you give it. For untrusted XML create the parser with `SafeParsers.newParser(...)` (or call `SafeParsers.harden(parser)`), which turns DOCTYPE processing off. See "Security" in the README.

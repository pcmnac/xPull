# 0001. From an Android Eclipse project to a plain Maven library

- Status: Accepted (the package names and coordinates are superseded by 0006)
- Date: 2026-12-09

## Context

xPull was an Eclipse/ADT Android library project plus an Android demo app, with no build file and committed jars,
IDE files and generated `R.java`. The library itself is plain Java over `org.xmlpull.v1`.

## Decision

- Build with Maven; sources moved with `git mv` to `src/main/java`; coordinates `com.github.pcmnac:xpull`. Public API and
  `com.google.code.xpull` package names are unchanged.
- `xmlpull:xmlpull` 1.1.3.4a is a `provided` dependency (Android ships the API); `net.sf.kxml:kxml2` 2.3.0 is a test dependency.
- The Android demo app, Eclipse/ADT files, generated sources, `android-support-v4.jar` and proguard files were removed
  (history kept). The demo's pure-Java sample models (Maven settings, RSS item) stay as test fixtures.
- The only source change: `DateTagParser` no longer uses `android.util.Log` or `@SuppressLint`.

## Consequences

- On a plain JVM a consumer must add an XmlPullParser implementation such as kxml2; Android already has one.
- The Android demo no longer exists and the Eclipse project cannot be opened as before.
- The library is not published to Maven Central; it is built from source.

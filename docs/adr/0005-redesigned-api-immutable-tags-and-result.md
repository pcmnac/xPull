# 0005. A redesigned API: immutable tags, a `Result`, explicit order and paths

- Status: Accepted
- Date: 2026-12-12
- Supersedes the API parts of: 0001 (package names)

## Context

The 0.1 API dates from 2013. `Tag` objects held the parsed value (`tag.val()`), so they could not be reused or shared between threads.
Matching looked at every descendant, which made wrapper elements accidentally transparent and let a `<title>` inside `<image>` be
taken for the channel title. The order of the declaration was always required. Errors were bare `RuntimeException`s without a position,
attributes had no support and namespaces were off.

## Decision

- `Tag<T>` is immutable (name or path, a `TagParser`, required, list, namespace). Values are returned in a `Result`, asked with the tag.
- `TagParser<T>` is a functional interface; `BaseTagParser`, `ITag*` and the `*Tag` subclasses are replaced by factory methods
  (`Tag.text`, `Tag.integer`, ...).
- Only direct children are matched. Going deeper is explicit, with a path (`"servers/server"`).
- `Order.ANY` is the default; `Order.SEQUENCE` keeps the old rule for those who want the order to be part of the contract.
- `XPullException extends XmlPullParserException` with line and column, so one `catch` covers malformed XML and a document that does not fit.
- `Attributes` helpers and `Tag.inNamespace` cover attributes and namespaces without changing the engine.
- It is a breaking change, made at 0.x on purpose, with [migration notes](../migration.md).

## Consequences

- Declared tags are constants: no per-parse allocation of tags, thread-safe by construction.
- Code written for 0.1 needs the changes listed in the migration notes.
- The engine is about 150 lines and streams; list and path handling live in one recursive routine.

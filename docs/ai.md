---
title: Use with AI assistants
description: 'How to give coding assistants and LLM tools accurate knowledge of xPull: llms.txt, llms-full.txt, Markdown pages, the agent skill and rules to paste into your project.'
---

# Use with AI assistants

xPull is small, and its whole model fits in a few lines, so an assistant uses it correctly when it has the right context. These are
the ways to provide it.

## What is available

| Resource | Where | Use it for |
| --- | --- | --- |
| `llms.txt` | [site root](https://pcmnac.github.io/xPull/llms.txt) | An index of the docs for tools that follow the llms.txt convention. |
| `llms-full.txt` | [site root](https://pcmnac.github.io/xPull/llms-full.txt) | Every page in one file, to paste into a prompt or a context window. |
| Markdown pages | add `.md` to any page URL | Clean text without the site chrome. |
| Agent skill | [`skills/xpull/SKILL.md`](https://github.com/pcmnac/xPull/blob/main/skills/xpull/SKILL.md) | Copy it to `.claude/skills/xpull/` (Claude Code) or point your assistant at it. |
| Javadoc | the `-javadoc.jar` on Maven Central, in your IDE | Signatures and the rules of each method. |
| Tested examples | `RecipesTest.java`, `ReadmeExampleTest.java` | Code that CI compiles and runs, so it is never out of date. |

## Rules to paste into your project

Add this to `AGENTS.md`, `CLAUDE.md`, `.cursorrules` or `.github/copilot-instructions.md` of an application that uses xPull:

```markdown
## Reading XML (xPull)

- Read XML with `XPull.parse(parser, tags...)` from `io.github.pcmnac:xpull`; do not hand-write `next()` / `nextText()` loops.
- Declare tags once as `static final` constants (`Tag.text`, `Tag.integer`, `Tag.list`, `Tag.of`, `.required()`); they are immutable
  and the values come back in a `Result` (`result.get(tag)`).
- Only direct children are matched. Use a path (`"channel/item"`) to go deeper; unknown elements are skipped.
- A `TagParser` is called on the start tag and must end on the end tag (`parser.nextText()` or a nested `XPull.parse`).
  Read attributes first, with `Attributes`.
- Create parsers for untrusted XML with `SafeParsers.newParser(...)` (DOCTYPE processing off).
- Read https://github.com/pcmnac/xPull/blob/main/skills/xpull/SKILL.md before changing XML code.
```

## For maintainers and contributors

The repository has an `AGENTS.md` (read by most coding agents; `CLAUDE.md` imports it) with the layout, the commands and the rules CI
enforces. The AI files of this site are generated at build time by `scripts/build-ai-files.py`, which fails the build when a page in
the navigation is missing, so they cannot silently go stale.

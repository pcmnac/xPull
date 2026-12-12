# 7. Documentation site with generated AI files

Date: 2026-12-12 · Status: accepted

## Context

The README cannot hold the concepts, recipes, the comparison and the security notes of a library meant as a reference. Code in docs
drifts from the code, and AI assistants need clean text, not rendered HTML.

## Decision

- A Zensical site (mkdocs.yml, strict) published with GitHub Pages from a workflow, with pinned, hash-locked Python requirements and
  a vendored Mermaid bundle fetched by a checked script.
- Every code block in `recipes.md` equals a region of `RecipesTest`, checked by `scripts/check-snippets.py` in CI.
- `scripts/build-ai-files.py` generates `llms.txt`, `llms-full.txt`, Markdown copies and JSON-LD at build time, failing when a page
  in the navigation is missing. An agent skill (`skills/xpull/SKILL.md`) and `AGENTS.md` cover the repository itself.

## Consequences

Docs examples are compiled and run on every build. The site has no hand-maintained duplicates. Cost: one more workflow and a small
script to keep.

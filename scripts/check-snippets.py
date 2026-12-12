#!/usr/bin/env python3
"""Checks that the Java code quoted in docs/ is the code of RecipesTest, so the documentation cannot drift from tested code.

In the test, mark a region with `// [start:name]` and `// [end:name]`. In a Markdown page, put `<!-- snippet:name -->` on the line
before a ```java fence. The block must equal the region (dedented). `--write` rewrites the blocks from the test.
Standard library only.
"""
import re
import sys
import textwrap
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCES = list((ROOT / "src" / "test").rglob("*.java"))
DOCS = ROOT / "docs"
write = "--write" in sys.argv


def regions():
    found = {}
    for f in SOURCES:
        text = f.read_text(encoding="utf-8")
        for m in re.finditer(r"^[ \t]*// \[start:([\w-]+)\]\n(.*?)^[ \t]*// \[end:\1\]\n", text, re.S | re.M):
            found[m.group(1)] = textwrap.dedent(m.group(2)).rstrip("\n")
    return found


def main():
    code = regions()
    problems, used = [], set()
    for page in sorted(DOCS.rglob("*.md")):
        text = page.read_text(encoding="utf-8")
        pattern = re.compile(r"(<!-- snippet:([\w-]+) -->\n```java\n)(.*?)(\n```)", re.S)

        def fix(m):
            name = m.group(2)
            used.add(name)
            if name not in code:
                problems.append(f"{page.relative_to(ROOT)}: unknown snippet '{name}'")
                return m.group(0)
            if m.group(3) != code[name]:
                if write:
                    return m.group(1) + code[name] + m.group(4)
                problems.append(f"{page.relative_to(ROOT)}: snippet '{name}' differs from the test")
            return m.group(0)

        new = pattern.sub(fix, text)
        if write and new != text:
            page.write_text(new, encoding="utf-8")
    unused = sorted(set(code) - used)
    if unused:
        problems.append("regions never quoted in docs/: " + ", ".join(unused))
    if problems and not write:
        print("\n".join(problems))
        sys.exit(1)
    print(f"check-snippets: {len(used)} snippets in sync")


main()

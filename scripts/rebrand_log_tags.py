#!/usr/bin/env python3
"""One-time miLauncher log-tag migration."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SKIP = {".git", ".gradle", "build", "node_modules", ".idea", ".kotlin"}
PATTERN = re.compile(r'(?P<prefix>\bLog\.(?:v|d|i|w|e)\s*\(\s*)"MM20"')


def main() -> None:
    changed_files = 0
    replacements = 0

    for path in ROOT.rglob("*"):
        if not path.is_file() or path.suffix not in {".kt", ".java"}:
            continue
        if any(part in SKIP for part in path.relative_to(ROOT).parts):
            continue
        try:
            content = path.read_text(encoding="utf-8")
        except (OSError, UnicodeDecodeError):
            continue

        updated, count = PATTERN.subn(r'\g<prefix>"miLauncher"', content)
        if count:
            path.write_text(updated, encoding="utf-8")
            changed_files += 1
            replacements += count

    leftovers = []
    for path in ROOT.rglob("*"):
        if not path.is_file() or path.suffix not in {".kt", ".java"}:
            continue
        if any(part in SKIP for part in path.relative_to(ROOT).parts):
            continue
        try:
            content = path.read_text(encoding="utf-8")
        except (OSError, UnicodeDecodeError):
            continue
        if PATTERN.search(content):
            leftovers.append(path.relative_to(ROOT).as_posix())

    if leftovers:
        raise SystemExit("Unmigrated MM20 log tags remain: " + ", ".join(leftovers[:50]))
    if replacements == 0:
        raise SystemExit("No MM20 Android log tags were found; refusing an empty migration.")

    print(f"Updated {replacements} MM20 log tags across {changed_files} Kotlin/Java files.")


if __name__ == "__main__":
    main()

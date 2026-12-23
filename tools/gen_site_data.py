#!/usr/bin/env python3
"""Regenerate site/assets/module-data.js from docs/MODULES.md."""

from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "docs" / "MODULES.md"
TARGET = ROOT / "site" / "assets" / "module-data.js"
MAX_OPTIONS = 4


def parse_modules(text: str) -> list[dict]:
    modules: list[dict] = []
    categories = re.split(r"^## ", text, flags=re.M)[1:]

    for section in categories:
        category = section.splitlines()[0].strip()
        blocks = re.split(r"^### ", section, flags=re.M)[1:]

        for block in blocks:
            lines = block.splitlines()
            name = lines[0].strip()

            description = ""
            for line in lines[1:]:
                stripped = line.strip()
                if not stripped:
                    continue
                if stripped.startswith("|") or stripped.startswith("**Buttons**"):
                    break
                description = stripped
                break

            options: list[dict] = []
            for line in lines:
                if not line.startswith("|") or line.startswith("|---") or line.startswith("| Option"):
                    continue
                parts = [part.strip() for part in line.strip().strip("|").split("|")]
                if len(parts) < 3:
                    continue
                default = re.split(r"\s{2,}\(", parts[2])[0].strip()
                options.append({"name": parts[0], "type": parts[1], "default": default})

            modules.append(
                {
                    "name": name,
                    "category": category,
                    "desc": description,
                    "options": options[:MAX_OPTIONS],
                }
            )

    return modules


def main() -> None:
    modules = parse_modules(SOURCE.read_text(encoding="utf-8"))
    TARGET.parent.mkdir(parents=True, exist_ok=True)
    payload = (
        "// Generated from docs/MODULES.md by tools/gen_site_data.py. Do not edit by hand.\n"
        "window.NEXO_MODULES = "
        + json.dumps(modules, ensure_ascii=False, indent=2)
        + ";\n"
    )
    TARGET.write_text(payload, encoding="utf-8")
    print(f"Wrote {len(modules)} modules to {TARGET.relative_to(ROOT)}")


if __name__ == "__main__":
    main()

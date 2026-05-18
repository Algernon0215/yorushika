# -*- coding: utf-8 -*-
"""移除紧邻的两个类级 JavaDoc，保留内容更详细的第一段。"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PAT = re.compile(r"/\*\*[\s\S]*?\*/\s*/\*\*[\s\S]*?\*/\s*", re.MULTILINE)


def pick_better(a: str, b: str) -> str:
    """保留较长的一段（通常更具体）。"""
    return a if len(a) >= len(b) else b


def fix(content: str) -> str:
    def repl(m: re.Match) -> str:
        full = m.group(0)
        parts = re.findall(r"/\*\*[\s\S]*?\*/", full)
        if len(parts) < 2:
            return full
        kept = parts[0]
        for p in parts[1:]:
            kept = pick_better(kept, p)
        return kept + "\n"

    prev = None
    while prev != content:
        prev = content
        content = PAT.sub(repl, content)
    return content


def main():
    n = 0
    for path in ROOT.rglob("*.java"):
        if "target" in path.parts or path.name == "package-info.java":
            continue
        text = path.read_text(encoding="utf-8")
        fixed = fix(text)
        if fixed != text:
            path.write_text(fixed, encoding="utf-8", newline="\n")
            n += 1
            print(path.relative_to(ROOT))
    print(f"Fixed {n} files")


if __name__ == "__main__":
    main()

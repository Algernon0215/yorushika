# -*- coding: utf-8 -*-
"""移除误加在字段、方法体内、重复位置的 JavaDoc。"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def is_field_line(line: str) -> bool:
    nl = line.strip()
    if not re.match(r"(private|protected|public)\s+", nl):
        return False
    if "(" in nl:
        return False
    return ";" in nl or nl.endswith("properties") or " final " in nl


def is_bad_doc_text(text: str) -> bool:
    t = text.replace("*", "").strip()
    if t.startswith("业务方法：if") or t.startswith("业务方法：for"):
        return True
    if re.match(r"业务方法：\w+。", t) and "Gateway" in t or "Filter" in t or "Service" in t:
        if "构造" not in t and "HTTP" not in t and "过滤器" not in t:
            return True
    return False


def read_doc_block(lines: list[str], i: int) -> tuple[int, str] | None:
    if lines[i].strip() != "/**":
        return None
    indent = re.match(r"^(\s*)", lines[i]).group(1)
    j = i + 1
    parts = []
    while j < len(lines):
        parts.append(lines[j])
        if lines[j].strip().endswith("*/"):
            break
        j += 1
    return j + 1, indent + "".join(parts)


def should_remove(indent: str, doc_text: str, next_line: str, class_name: str) -> bool:
    if is_bad_doc_text(doc_text):
        return True
    if len(indent) >= 8:
        return True
    if is_field_line(next_line):
        return True
    if re.match(r"^\s{8,}(return|if|for|while|throw)\b", next_line):
        return True
    return False


def process(content: str, class_name: str) -> tuple[str, int]:
    lines = content.splitlines(keepends=True)
    out: list[str] = []
    i = 0
    removed = 0
    seen_docs: set[str] = set()
    while i < len(lines):
        if lines[i].strip() == "/**":
            end, doc_text = read_doc_block(lines, i)
            if end is None:
                out.append(lines[i])
                i += 1
                continue
            indent = re.match(r"^(\s*)", lines[i]).group(1)
            next_line = lines[end] if end < len(lines) else ""
            # 跳过中间只有注解的重复 JavaDoc
            skip = end
            while skip < len(lines) and (
                lines[skip].strip().startswith("@") or lines[skip].strip() == ""
            ):
                if lines[skip].strip().startswith("/**"):
                    break
                skip += 1
            if skip < len(lines) and lines[skip].strip() == "/**":
                end2, doc2 = read_doc_block(lines, skip)
                if doc2 == doc_text:
                    removed += 1
                    i = end
                    continue
            norm = re.sub(r"\s+", "", doc_text)
            if norm in seen_docs and len(indent) == 4:
                removed += 1
                i = end
                continue
            if should_remove(indent, doc_text, next_line, class_name):
                removed += 1
                i = end
                continue
            seen_docs.add(norm)
            out.extend(lines[i:end])
            i = end
            continue
        out.append(lines[i])
        i += 1
    return "".join(out), removed


def main():
    total = 0
    for path in ROOT.rglob("*.java"):
        if "target" in path.parts or path.name == "package-info.java":
            continue
        text = path.read_text(encoding="utf-8")
        m = re.search(r"public\s+(?:class|record)\s+(\w+)", text)
        cn = m.group(1) if m else ""
        fixed, n = process(text, cn)
        if n:
            path.write_text(fixed, encoding="utf-8")
            total += n
    print("removed blocks:", total)


if __name__ == "__main__":
    main()

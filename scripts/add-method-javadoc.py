# -*- coding: utf-8 -*-
"""为 Java 源文件中的方法/构造器补充 JavaDoc（已有则跳过）。"""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

METHOD_HINTS: dict[str, str] = {
    "main": "Spring Boot 应用启动入口。",
    "filter": "过滤器核心逻辑：处理请求并调用后续链。",
    "getOrder": "返回过滤器/组件的执行顺序（越小越优先）。",
    "preHandle": "请求进入 Controller 前：鉴权、注入用户上下文等。",
    "afterCompletion": "请求完成后清理资源或 MDC。",
    "addResourceHandlers": "注册静态资源或文件目录映射。",
    "addInterceptors": "注册 MVC 拦截器及拦截路径。",
    "addCorsMappings": "配置跨域 CORS 规则。",
    "handle": "统一处理异常并返回 R 错误体。",
    "isExcluded": "判断请求路径是否命中排除规则（不打访问日志等）。",
    "ok": "构造成功响应 R。",
    "fail": "构造失败响应 R。",
    "mockPay": "假支付：将待支付单置为 PAID 并触发扣库存等后续逻辑。",
    "createFromCart": "根据当前用户购物车创建待支付单。",
    "listMyOrders": "查询当前用户的支付单列表。",
    "listMyOrdersPage": "分页查询当前用户支付单，支持状态/关键字/时间筛选。",
    "toView": "将实体转换为对外展示的视图对象。",
    "decreaseStockForPaidOrder": "支付成功后按订单行扣减可售库存（内部接口）。",
    "reindexAll": "全量拉取上架商品并重建 Elasticsearch 索引。",
    "searchProducts": "按关键字分页搜索商品。",
    "suggest": "商品名 completion 前缀联想。",
}

SKIP_METHODS = {"equals", "hashCode", "toString", "clone", "finalize"}

VIS_RE = re.compile(r"^\s*(public|protected|private)\s+")
ANN_RE = re.compile(r"^\s*@\w+")
SIG_END_RE = re.compile(r"\)\s*(throws\s+[\w.<>,\s]+)?\s*\{\s*$")
SIG_CONT_RE = re.compile(r"\)\s*(throws\s+[\w.<>,\s]+)?\s*$")
NAME_RE = re.compile(r"\b([a-zA-Z_]\w*)\s*\([^;]*$")


def has_javadoc_before(lines: list[str], start: int) -> bool:
    i = start - 1
    while i >= 0 and lines[i].strip() == "":
        i -= 1
    if i < 0:
        return False
    if lines[i].strip().endswith("*/"):
        j = i
        while j >= 0:
            if "/**" in lines[j]:
                return True
            if lines[j].strip() and not lines[j].strip().startswith("*"):
                break
            j -= 1
    return False


def extract_method_name(sig_lines: list[str]) -> str | None:
    text = " ".join(s.strip() for s in sig_lines)
    if "(" not in text:
        return None
    before = text[: text.rfind("(")]
    m = re.search(r"(\w+)\s*$", before)
    return m.group(1) if m else None


def is_constructor(sig_lines: list[str], class_name: str) -> bool:
    text = " ".join(s.strip() for s in sig_lines)
    return class_name in text and "(" in text and not VIS_RE.search(sig_lines[0]) and "class" not in text and "interface" not in text


def describe_method(name: str, sig_lines: list[str], class_name: str, is_ctor: bool) -> str:
    ann_text = " ".join(s.strip() for s in sig_lines if ANN_RE.match(s))
    if is_ctor:
        return f"构造 {class_name}，注入依赖或初始化组件。"
    if name in METHOD_HINTS:
        return METHOD_HINTS[name]
    if name in SKIP_METHODS:
        return f"默认实现：{name}。"
    if "@Override" in ann_text or "@ override" in ann_text.lower():
        return f"接口/父类方法实现：{name}。"
    if "GetMapping" in ann_text:
        return f"HTTP GET 接口：{name}。"
    if "PostMapping" in ann_text:
        return f"HTTP POST 接口：{name}。"
    if "PutMapping" in ann_text:
        return f"HTTP PUT 接口：{name}。"
    if "DeleteMapping" in ann_text:
        return f"HTTP DELETE 接口：{name}。"
    if "Bean" in ann_text:
        return f"声明 Spring Bean：{name}。"
    if "EventListener" in ann_text or "RabbitListener" in ann_text:
        return f"消息监听回调：{name}。"
    if name.startswith("get") and len(name) > 3:
        return f"获取 {name[3:]} 配置或属性。"
    if name.startswith("set") and len(name) > 3:
        return f"设置 {name[3:]}。"
    if name.startswith("is") and len(name) > 2:
        return f"判断 {name[2:]} 是否成立。"
    if name.startswith("list"):
        return f"查询 {name[4:]} 列表。"
    if name.startswith("find"):
        return f"按条件查询 {name[4:]}。"
    if name.startswith("create") or name.startswith("add"):
        suffix = name[6:] if name.startswith("create") else name[3:]
        return f"创建/新增 {suffix or '资源'}。"
    if name.startswith("update"):
        return f"更新 {name[6:]}。"
    if name.startswith("delete") or name.startswith("remove"):
        suffix = name[6:] if name.startswith("delete") else name[6:]
        return f"删除 {suffix or '资源'}。"
    if name.startswith("build"):
        return f"构建 {name[5:]} 对象。"
    if name.startswith("to"):
        return f"转换为 {name[2:]}。"
    if name.startswith("normalize"):
        return f"规范化 {name[9:]} 入参。"
    if name.startswith("validate"):
        return f"校验 {name[8:]}。"
    return f"业务方法：{name}。"


def find_methods(lines: list[str], class_name: str) -> list[tuple[int, list[str], str | None, bool]]:
    """返回 (插入行号, 签名行块, 方法名, 是否构造器)。"""
    results = []
    i = 0
    n = len(lines)
    while i < n:
        line = lines[i]
        stripped = line.strip()
        if not stripped or stripped.startswith("//"):
            i += 1
            continue
        if stripped.startswith("class ") or stripped.startswith("record ") or stripped.startswith("interface "):
            i += 1
            continue
        # 跳过字段、静态常量
        if re.match(r"^\s*(public|protected|private)\s+static\s+final\s+", line):
            i += 1
            continue
        if re.match(r"^\s*(public|protected|private)\s+[\w<>,\s\[\]]+\s+\w+\s*=", line):
            i += 1
            continue
        if (
            stripped.startswith("@")
            or VIS_RE.match(line)
            or re.match(r"^\s*[\w<>,\s\[\]?]+\s+\w+\s*\(", line)  # 包可见方法
        ):
            block_start = i
            block = []
            while i < n and ANN_RE.match(lines[i]):
                block.append(lines[i])
                i += 1
            if i < n and (VIS_RE.match(lines[i]) or "(" in lines[i]):
                pass  # 当前行留给下面 while 收集
            while i < n:
                block.append(lines[i])
                if SIG_END_RE.search(lines[i]) or re.search(r"\)\s*;\s*$", lines[i]):
                    i += 1
                    break
                if SIG_CONT_RE.search(lines[i]) and i + 1 < n and lines[i + 1].strip().startswith("{"):
                    i += 1
                    block.append(lines[i])
                    i += 1
                    break
                i += 1
                if i >= n:
                    break
                if lines[i].strip() == "{" and ")" in block[-1]:
                    block.append(lines[i])
                    i += 1
                    break
            if not block:
                continue
            sig_text = " ".join(b.strip() for b in block)
            if "(" not in sig_text or "class " in sig_text or "enum " in sig_text:
                continue
            name = extract_method_name(block)
            ctor = name is None or (name == class_name and VIS_RE.match(block[0]) is None)
            if name is None and not ctor:
                m = re.search(r"\b(" + re.escape(class_name) + r")\s*\(", sig_text)
                if m:
                    name = class_name
                    ctor = True
            if name is None:
                continue
            if name in SKIP_METHODS and "@Override" not in sig_text:
                continue
            insert_at = block_start
            if not has_javadoc_before(lines, insert_at):
                results.append((insert_at, block, name, ctor))
            continue
        i += 1
    return results


def is_class_level_member_line(line: str) -> bool:
    """仅类成员级（4 空格缩进），排除方法体内语句。"""
    if not re.match(r"^ {4}\S", line):
        return False
    if re.match(r"^ {8,}", line):
        return False
    stripped = line.strip()
    if stripped.startswith("return ") or stripped.startswith("if ") or stripped.startswith("throw "):
        return False
    if re.match(r"^ {4}(private|protected|public)\s+[\w<>,\s\[\]?]+\s+\w+\s*;", line) and "(" not in line:
        return False
    return True


def find_methods_simple(lines: list[str], class_name: str) -> list[tuple[int, str, bool]]:
    """单行签名兜底扫描。"""
    found = []
    for i, line in enumerate(lines):
        if not is_class_level_member_line(line) and not (
            line.strip().startswith("@") and i + 1 < len(lines) and is_class_level_member_line(lines[i + 1])
        ):
            continue
        if " class " in line or line.strip().startswith("class "):
            continue
        if not re.search(r"\)\s*(\{|;|\s*throws\b)", line):
            continue
        if re.search(r"\s=\s*", line) and "{" not in line.split("=")[0]:
            continue
        if re.match(r"^\s*(public|protected|private)\s+static\s+final\s+", line):
            continue
        m = re.search(r"\b([a-zA-Z_]\w*)\s*\(", line)
        if not m:
            continue
        name = m.group(1)
        if name in ("if", "for", "while", "switch", "catch", "synchronized"):
            continue
        ctor = name == class_name
        if has_javadoc_before(lines, i):
            continue
        found.append((i, name, ctor))
    return found


def get_class_name(content: str) -> str:
    m = re.search(r"public\s+(?:class|record)\s+(\w+)", content)
    return m.group(1) if m else "Unknown"


def process_file(path: Path) -> bool:
    content = path.read_text(encoding="utf-8")
    lines = content.splitlines(keepends=True)
    class_name = get_class_name(content)
    methods = find_methods(lines, class_name)
    documented = {m[0] for m in methods}
    for insert_at, name, is_ctor in find_methods_simple(lines, class_name):
        if insert_at in documented:
            continue
        if has_javadoc_before(lines, insert_at):
            continue
        methods.append((insert_at, [lines[insert_at]], name, is_ctor))
    if not methods:
        return False
    methods.sort(key=lambda x: x[0], reverse=True)
    changed = False
    for insert_at, block, name, is_ctor in methods:
        desc = describe_method(name or class_name, block, class_name, is_ctor)
        indent = re.match(r"^(\s*)", block[0]).group(1)
        doc = (
            f"{indent}/**\n"
            f"{indent} * {desc}\n"
            f"{indent} */\n"
        )
        lines.insert(insert_at, doc)
        changed = True
    if changed:
        path.write_text("".join(lines), encoding="utf-8")
    return changed


def main():
    updated = []
    for path in sorted(ROOT.rglob("*.java")):
        if "target" in path.parts or path.name == "package-info.java":
            continue
        if process_file(path):
            updated.append(str(path.relative_to(ROOT)))
    print(f"Updated {len(updated)} files")
    for p in updated:
        print(" ", p)


if __name__ == "__main__":
    main()

# -*- coding: utf-8 -*-
"""为 online-mall 各模块 Java 类补充类级 JavaDoc（仅缺失时插入）。"""
from __future__ import annotations

import os
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

MODULE_DESC = {
    "mall-common": "公共模块：统一 API 响应 R、错误码、跨服务 DTO、MQ 消息体。",
    "mall-logging": "日志模块：HTTP 访问日志、traceId 写入 MDC，供各微服务自动装配。",
    "mall-gateway": "API 网关：路由转发、JWT 校验、CORS、匿名路径放行。",
    "mall-auth": "认证中心：注册登录、JWT 签发、Refresh Token 与 Redis 会话。",
    "mall-cart": "购物车服务：登录用户购物车 CRUD，Redis 存储。",
    "mall-product": "商品中心：商品/首页布局、库存、对内校验与扣库存接口。",
    "mall-payment": "支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。",
    "mall-address": "收货地址服务：用户地址 CRUD，供下单快照。",
    "mall-search": "搜索服务：Elasticsearch 商品检索与联想、全量重建索引。",
    "mall-demo": "演示聚合：静态商城页、Feign 调用、搜索降级兜底。",
}

# 类名 -> 补充说明（优先于启发式）
CLASS_HINTS: dict[str, str] = {
    "PaymentGlobalTxService": "Seata 全局事务：mock-pay 时跨库扣库存并更新支付单为 PAID。",
    "PaymentService": "支付单业务：创建待支付、假支付、列表分页、超时置 EXPIRED。",
    "PayOrder": "支付单表 pay_order 实体，含购物车/地址快照 JSON。",
    "PayOrderMapper": "支付单 MyBatis 访问：按用户查询、乐观更新状态。",
    "AddressController": "C 端收货地址 REST：/api/address，须 JWT。",
    "AddressService": "地址业务：列表、默认地址、增删改、设默认。",
    "UserAddress": "user_address 表实体。",
    "UserAddressMapper": "地址表 MyBatis 接口。",
    "AddressUpsertRequest": "新增/修改地址请求体。",
    "AddressAuthInterceptor": "解析 Bearer JWT，注入当前 userId。",
    "AddressGlobalExceptionHandler": "地址服务全局异常 → 统一 R 错误体。",
    "MallAddressJwtProperties": "JWT 密钥配置，须与 mall-auth 一致。",
    "ProductService": "商品与首页聚合、上下架、对内校验、支付后扣库存。",
    "ProductMapper": "商品主表 mall_product 访问。",
    "ProductInventoryMapper": "可售库存表 mall_product_inventory 访问。",
    "HomeLayoutMapper": "首页分类/轮播/促销位查询。",
    "HomeBanner": "首页轮播图实体。",
    "HomeCategory": "首页左侧分类导航实体。",
    "HomePromo": "首页右侧促销位实体。",
    "ProductSearchService": "ES 索引维护、商品搜索、completion 联想。",
    "ProductCatalogClient": "Feign 拉取 mall-product 上架商品构建索引。",
    "CartService": "购物车行读写、合并数量、校验商品可售。",
    "OrderCreatedCartListener": "消费订单已创建事件后清空对应用户购物车。",
    "MallCartRabbitConfig": "购物车模块 RabbitMQ 队列/绑定声明。",
    "MallLoggingAutoConfiguration": "Spring Boot 自动配置：注册访问日志与 traceId 过滤器。",
    "JwtAuthenticationGlobalFilter": "网关全局过滤器：校验 JWT、注入 X-User-Id 等头。",
}


def module_from_path(path: Path) -> str:
    parts = path.parts
    for i, p in enumerate(parts):
        if p.startswith("mall-"):
            return p
    return ""


def describe_class(module: str, class_name: str, rel_path: str) -> str:
    if class_name in CLASS_HINTS:
        body = CLASS_HINTS[class_name]
    elif class_name.endswith("Application"):
        body = f"{module} 微服务 Spring Boot 启动类，注册 Nacos 并加载本模块配置。"
    elif "Controller" in class_name:
        body = f"REST 控制器，对外暴露 {module} 相关 HTTP API（经网关路由）。"
    elif class_name.endswith("Service"):
        body = f"业务服务层，封装 {module} 核心领域逻辑与事务边界。"
    elif class_name.endswith("Mapper"):
        body = "MyBatis Mapper，负责数据库读写。"
    elif class_name.endswith("Client"):
        body = "OpenFeign 客户端，调用其它微服务内部 API。"
    elif "Interceptor" in class_name:
        body = "Spring MVC 拦截器：鉴权或内部密钥校验。"
    elif "GlobalFilter" in class_name or class_name.endswith("Filter"):
        body = "Web 过滤器：请求前后处理（鉴权、日志、traceId 等）。"
    elif "Listener" in class_name:
        body = "RabbitMQ 消息监听器，消费队列中的领域事件。"
    elif "Publisher" in class_name:
        body = "RabbitMQ 消息发布者，向交换机投递事件。"
    elif class_name.endswith("Properties"):
        body = "绑定 application.yml 中的配置项（@ConfigurationProperties）。"
    elif "ExceptionHandler" in class_name:
        body = "全局异常处理，将异常转换为 R 统一 JSON。"
    elif class_name.endswith("Config") or class_name == "WebMvcConfig":
        body = "Spring 配置类：注册 Bean、拦截器、资源映射等。"
    elif class_name.endswith("Entity") or rel_path.replace("\\", "/").find("/entity/") >= 0:
        body = "数据库表映射实体（与 MyBatis 配合）。"
    elif "/dto/" in rel_path.replace("\\", "/") or class_name.endswith("Request") or class_name.endswith("View"):
        body = "API 传输对象：请求参数或响应视图。"
    elif class_name.endswith("Event"):
        body = "MQ 事件消息体，跨服务异步通知。"
    elif class_name == "WebMvcConfig":
        body = "注册本模块 MVC 拦截器与 CORS 等 Web 配置。"
    else:
        body = f"{class_name}，属于 {module} 模块。"

    mod_desc = MODULE_DESC.get(module, "")
    if mod_desc and not body.startswith(mod_desc[:4]):
        return f"{body}\n * <p>所属模块：{mod_desc}"
    return body


def has_class_javadoc(content: str, class_name: str) -> bool:
    m = re.search(
        r"(?m)^public\s+(?:class|interface|enum|record)\s+" + re.escape(class_name),
        content,
    )
    if not m:
        return True
    before = content[: m.start()]
    return bool(re.search(r"/\*\*[\s\S]*?\*/\s*$", before[-1200:]))


def insert_javadoc(content: str, class_name: str, javadoc: str) -> str:
    pattern = (
        r"(?m)^((?:@\w+(?:\([^)]*\))?\s*\n)*)"
        r"(public\s+(?:class|interface|enum|record)\s+"
        + re.escape(class_name)
        + r"\b)"
    )
    block = "/**\n * " + javadoc.replace("\n", "\n * ") + "\n */\n"
    new_content, n = re.subn(pattern, block + r"\1\2", content, count=1)
    return new_content if n else content


def process_file(path: Path) -> bool:
    content = path.read_text(encoding="utf-8")
    m = re.search(r"(?m)^public\s+(?:class|interface|enum|record)\s+(\w+)", content)
    if not m:
        return False
    class_name = m.group(1)
    if has_class_javadoc(content, class_name):
        return False
    module = module_from_path(path)
    rel = str(path.relative_to(ROOT))
    desc = describe_class(module, class_name, rel)
    new_content = insert_javadoc(content, class_name, desc)
    if new_content != content:
        path.write_text(new_content, encoding="utf-8", newline="\n")
        return True
    return False


def write_package_infos():
    packages = {
        "mall-common": ("com.onlinemall.common", MODULE_DESC["mall-common"]),
        "mall-logging": ("com.onlinemall.logging", MODULE_DESC["mall-logging"]),
        "mall-gateway": ("com.onlinemall.gateway", MODULE_DESC["mall-gateway"]),
        "mall-auth": ("com.onlinemall.auth", MODULE_DESC["mall-auth"]),
        "mall-cart": ("com.onlinemall.cart", MODULE_DESC["mall-cart"]),
        "mall-product": ("com.onlinemall.product", MODULE_DESC["mall-product"]),
        "mall-payment": ("com.onlinemall.payment", MODULE_DESC["mall-payment"]),
        "mall-address": ("com.onlinemall.address", MODULE_DESC["mall-address"]),
        "mall-search": ("com.onlinemall.search", MODULE_DESC["mall-search"]),
        "mall-demo": ("com.onlinemall.demo", MODULE_DESC["mall-demo"]),
    }
    for mod, (pkg, desc) in packages.items():
        dir_path = ROOT / mod / "src/main/java" / pkg.replace(".", "/")
        dir_path.mkdir(parents=True, exist_ok=True)
        info = dir_path / "package-info.java"
        text = f"/**\n * {desc}\n */\npackage {pkg};\n"
        if not info.exists() or info.read_text(encoding="utf-8") != text:
            info.write_text(text, encoding="utf-8", newline="\n")


def main():
    updated = []
    for dirpath, _, files in os.walk(ROOT):
        if "target" in dirpath or "scripts" in dirpath:
            continue
        for f in files:
            if not f.endswith(".java") or f == "package-info.java":
                continue
            path = Path(dirpath) / f
            if process_file(path):
                updated.append(str(path.relative_to(ROOT)))
    write_package_infos()
    print(f"Updated {len(updated)} Java files")
    for p in sorted(updated):
        print(" ", p)


if __name__ == "__main__":
    main()

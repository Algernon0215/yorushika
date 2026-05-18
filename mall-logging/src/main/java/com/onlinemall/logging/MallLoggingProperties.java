package com.onlinemall.logging;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 统一日志开关：链路 TraceId（MDC + 可选响应头）与 HTTP 一行访问日志。
 *
 * <p>建议在 logback 或 logging.pattern.console 中带上 {@code %X{traceId}} 便于检索。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "mall.logging")
public class MallLoggingProperties {

    /** 总开关；关闭时不注册任何 Filter/WebFilter。 */
    private boolean enabled = true;

    private final Trace trace = new Trace();
    private final Access access = new Access();

    @Getter
    @Setter
    public static class Trace {
        /** 是否解析/生成 TraceId 并写入 MDC（Servlet）或仅写响应头（Gateway WebFlux 默认不写 MDC）。 */
        private boolean enabled = true;

        /** 从该请求头读取上游 TraceId；为空则生成 UUID（无连字符）。 */
        private String header = "X-Trace-Id";

        /** 是否把 TraceId 写回响应头，便于前端与下游关联。 */
        private boolean addResponseHeader = true;

        /** 写入响应头时使用的名称，默认与 {@link #header} 相同。 */
        private String responseHeader = "X-Trace-Id";
    }

    @Getter
    @Setter
    public static class Access {
        /** 是否输出一行 HTTP 访问日志（完成时打印 method、path、status、耗时）。 */
        private boolean enabled = true;

        private List<String> excludePatterns = new ArrayList<>(List.of("/actuator/**"));
    }
}

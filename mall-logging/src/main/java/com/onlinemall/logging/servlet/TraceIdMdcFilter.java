package com.onlinemall.logging.servlet;

import com.onlinemall.logging.MallLoggingProperties;
import com.onlinemall.logging.mdc.MdcKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 解析或生成 TraceId，写入 MDC 与（可选）响应头；请求结束时清理 MDC。
 */
public class TraceIdMdcFilter extends OncePerRequestFilter implements Ordered {

    private final MallLoggingProperties properties;

    /**
     * 构造 TraceIdMdcFilter，注入依赖或初始化组件。
     */
    public TraceIdMdcFilter(MallLoggingProperties properties) {
        this.properties = properties;
    }

    /**
     * 接口/父类方法实现：isEnabled。
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        MallLoggingProperties.Trace trace = properties.getTrace();
        if (!trace.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }
        String headerName = trace.getHeader();
        String incoming = request.getHeader(headerName);
        String traceId =
                incoming != null && !incoming.isBlank()
                        ? incoming.trim()
                        : UUID.randomUUID().toString().replace("-", "");
        MDC.put(MdcKeys.TRACE_ID, traceId);
        if (trace.isAddResponseHeader()) {
            String rh = trace.getResponseHeader();
            if (rh == null || rh.isBlank()) {
                rh = headerName;
            }
            response.setHeader(rh, traceId);
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MdcKeys.TRACE_ID);
        }
    }

    @Override
    /**
     * 返回过滤器/组件的执行顺序（越小越优先）。
     */
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

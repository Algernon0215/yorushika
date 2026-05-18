package com.onlinemall.logging.servlet;

import com.onlinemall.logging.MallLoggingProperties;
import com.onlinemall.logging.mdc.MdcKeys;
import com.onlinemall.logging.support.AccessLogSupport;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

/** 请求结束时输出一行访问日志（含 MDC 中的 traceId）。 */
public class HttpAccessLogFilter extends OncePerRequestFilter implements Ordered {

    private static final Logger ACCESS = LoggerFactory.getLogger("com.onlinemall.logging.ACCESS");

    private final MallLoggingProperties properties;

    /**
     * 构造 HttpAccessLogFilter，注入依赖或初始化组件。
     */
    public HttpAccessLogFilter(MallLoggingProperties properties) {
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
        String path = request.getRequestURI();
        if (!properties.getAccess().isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }
        if (AccessLogSupport.isExcluded(path, properties.getAccess().getExcludePatterns())) {
            filterChain.doFilter(request, response);
            return;
        }
        long start = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000L;
            if (ACCESS.isInfoEnabled()) {
                String tid = MDC.get(MdcKeys.TRACE_ID);
                ACCESS.info(
                        "{} {} {} {}ms traceId={}",
                        request.getMethod(),
                        path,
                        response.getStatus(),
                        ms,
                        tid != null && !tid.isBlank() ? tid : "-");
            }
        }
    }

    @Override
    /**
     * 返回过滤器/组件的执行顺序（越小越优先）。
     */
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;
    }
}

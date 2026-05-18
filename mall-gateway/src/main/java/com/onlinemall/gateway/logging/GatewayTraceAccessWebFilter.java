package com.onlinemall.gateway.logging;

import com.onlinemall.logging.MallLoggingProperties;
import com.onlinemall.logging.support.AccessLogSupport;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Web 过滤器：请求前后处理（鉴权、日志、traceId 等）。
 * <p>所属模块：API 网关：路由转发、JWT 校验、CORS、匿名路径放行。
 */
@Component
public class GatewayTraceAccessWebFilter implements WebFilter, Ordered {

    private static final Logger ACCESS = LoggerFactory.getLogger("com.onlinemall.logging.ACCESS");

    private final MallLoggingProperties properties;

    /**
     * 构造 GatewayTraceAccessWebFilter，注入依赖或初始化组件。
     */
    public GatewayTraceAccessWebFilter(MallLoggingProperties properties) {
        this.properties = properties;
    }

    /**
     * 过滤器核心逻辑：处理请求并调用后续链。
     */
    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        if (!properties.isEnabled()) {
            return chain.filter(exchange);
        }
        MallLoggingProperties.Trace trace = properties.getTrace();
        MallLoggingProperties.Access access = properties.getAccess();
        if (!trace.isEnabled() && !access.isEnabled()) {
            return chain.filter(exchange);
        }

        ServerHttpRequest req = exchange.getRequest();
        String path = req.getURI().getPath();
        boolean excluded = AccessLogSupport.isExcluded(path, access.getExcludePatterns());

        String traceId = "";
        if (trace.isEnabled()) {
            String headerName = trace.getHeader();
            String incoming = req.getHeaders().getFirst(headerName);
            traceId =
                    incoming != null && !incoming.isBlank()
                            ? incoming.trim()
                            : UUID.randomUUID().toString().replace("-", "");
            if (trace.isAddResponseHeader()) {
                String rh = trace.getResponseHeader();
                if (rh == null || rh.isBlank()) {
                    rh = headerName;
                }
                exchange.getResponse().getHeaders().set(rh, traceId);
            }
        }

        long start = System.nanoTime();
        final String idForLog = traceId;
        final boolean logLine = !excluded && access.isEnabled();

        return chain
                .filter(exchange)
                .doFinally(
                        signalType -> {
                            if (!logLine || !ACCESS.isInfoEnabled()) {
                                return;
                            }
                            long ms = (System.nanoTime() - start) / 1_000_000L;
                            var status = exchange.getResponse().getStatusCode();
                            int code = status != null ? status.value() : 0;
                            ACCESS.info(
                                    "{} {} {} {}ms traceId={}",
                                    req.getMethod(),
                                    path,
                                    code,
                                    ms,
                                    idForLog.isEmpty() ? "-" : idForLog);
                        });
    }

    /**
     * 返回过滤器/组件的执行顺序（越小越优先）。
     */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

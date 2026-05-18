package com.onlinemall.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.gateway.config.GatewaySecurityProperties;
import com.onlinemall.gateway.config.MallJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * 全局 JWT 校验：对非放行路径要求 {@code Authorization: Bearer}，校验通过后向下游注入 {@code
 * X-User-Id}、{@code X-Username}。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private final GatewaySecurityProperties securityProperties;
    private final MallJwtProperties mallJwtProperties;
    private final ObjectMapper objectMapper;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private SecretKey secretKey;

    @PostConstruct
    /**
     * 业务方法：initKey。
     */
    void initKey() {
        byte[] bytes = mallJwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("mall.jwt.secret 长度至少 32 字节（UTF-8），与 mall-auth 保持一致");
        }
        this.secretKey = Keys.hmacShaKeyFor(bytes);
    }

    @Override
    /**
     * 过滤器核心逻辑：处理请求并调用后续链。
     */
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!securityProperties.isJwtCheckEnabled()) {
            return chain.filter(exchange);
        }
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequest().getMethod().name())) {
            return chain.filter(exchange);
        }
        String path = exchange.getRequest().getURI().getPath();
        if (isPermit(path)) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return writeUnauthorized(exchange, "缺少或格式错误的 Authorization 头");
        }
        String token = auth.substring(7).trim();

        return Mono.fromCallable(() -> parseClaims(token))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(
                        claims -> {
                            Long userId = Long.parseLong(claims.getSubject());
                            String username = claims.get("username", String.class);
                            ServerHttpRequest mutated =
                                    exchange.getRequest()
                                            .mutate()
                                            .header("X-User-Id", String.valueOf(userId))
                                            .header("X-Username", username != null ? username : "")
                                            .build();
                            return chain.filter(exchange.mutate().request(mutated).build());
                        })
                .onErrorResume(
                        e -> {
                            if (e instanceof JwtException || e instanceof IllegalArgumentException) {
                                log.debug("JWT 校验失败: {}", e.getMessage());
                                return writeUnauthorized(exchange, ResultCode.UNAUTHORIZED.getMessage());
                            }
                            return Mono.error(e);
                        });
    }

    /**
     * 判断 Permit 是否成立。
     */
    private boolean isPermit(String path) {
        List<String> patterns = securityProperties.getPermitPatterns();
        if (patterns == null) {
            return false;
        }
        for (String p : patterns) {
            if (pathMatcher.match(p, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 业务方法：parseClaims。
     */
    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
    }

    /**
     * 业务方法：writeUnauthorized。
     */
    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(R.fail(ResultCode.UNAUTHORIZED.getCode(), message));
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception ex) {
            return Mono.error(ex);
        }
    }

    @Override
    /**
     * 返回过滤器/组件的执行顺序（越小越优先）。
     */
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 50;
    }
}

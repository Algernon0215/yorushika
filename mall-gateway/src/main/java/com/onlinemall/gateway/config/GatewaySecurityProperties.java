package com.onlinemall.gateway.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：API 网关：路由转发、JWT 校验、CORS、匿名路径放行。
 */
@Data
@ConfigurationProperties(prefix = "mall.gateway.security")
public class GatewaySecurityProperties {

    /** 是否启用全局 JWT 校验（关闭后所有请求直接放行，仅适合排障） */
    private boolean jwtCheckEnabled = true;

    /**
     * 放行路径：登录注册、静态资源、健康探测等；未在此列表且非放行的业务接口需携带合法 Bearer
     * Token。
     */
    private List<String> permitPatterns = defaultPermits();

    /**
     * 业务方法：defaultPermits。
     */
    private static List<String> defaultPermits() {
        List<String> list = new ArrayList<>();
        list.add("/auth/login");
        list.add("/auth/register");
        list.add("/");
        list.add("/index.html");
        list.add("/login.html");
        list.add("/register.html");
        list.add("/cart.html");
        list.add("/product-detail.html");
        list.add("/css/**");
        list.add("/js/**");
        list.add("/favicon.ico");
        list.add("/piture/**");
        list.add("/api/demo/ping");
        list.add("/api/product/products");
        list.add("/api/product/products/**");
        list.add("/api/product/home");
        list.add("/api/search/products");
        list.add("/api/search/products/**");
        list.add("/api/search/suggest");
        list.add("/api/search/suggest/**");
        return list;
    }
}

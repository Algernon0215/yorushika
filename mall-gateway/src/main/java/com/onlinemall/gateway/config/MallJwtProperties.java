package com.onlinemall.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：API 网关：路由转发、JWT 校验、CORS、匿名路径放行。
 */
@Data
@ConfigurationProperties(prefix = "mall.jwt")
public class MallJwtProperties {

    /** HS256 密钥 UTF-8 字节长度须 ≥32，须与 mall-auth 配置完全一致 */
    private String secret = "change-me-please-use-at-least-32-characters-long";
}

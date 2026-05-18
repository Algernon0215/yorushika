package com.onlinemall.cart.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：购物车服务：登录用户购物车 CRUD，Redis 存储。
 */
@Data
@ConfigurationProperties(prefix = "mall.jwt")
public class MallCartJwtProperties {

    private String secret = "change-me-please-use-at-least-32-characters-long";
}

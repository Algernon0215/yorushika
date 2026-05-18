package com.onlinemall.search.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 绑定 application.yml 中的配置项（@ConfigurationProperties）。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@Data
@ConfigurationProperties(prefix = "mall.search")
public class MallSearchProperties {

    /** 与 mall-product 的 {@code mall.product.internal-inventory-secret} 一致，请求头 {@code X-Mall-Product-Internal}。 */
    private String productInternalSecret =
            "online-mall-internal-inventory-secret-change-me!!";

    /** 管理端触发全量重建 ES 索引：请求头 {@code X-Mall-Search-Admin}。 */
    private String adminSecret = "online-mall-search-admin-secret-change-me!!";

    /** ES 商品索引名。 */
    private String productIndex = "mall-products";
}

package com.onlinemall.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

/**
 * 商品摘要 DTO（列表/详情/购物车校验），供 mall-product 与各服务 Feign 反序列化共用。
 *
 * @param stock 可售数量，对应库表 mall_product_inventory.available_quantity（列表/详情 JOIN 得到）。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MallProductItem(
        long id,
        String name,
        BigDecimal price,
        String tag,
        /** 无 coverImage 时前端用该 CSS 类作色块封面 */
        String coverClass,
        int stock,
        /** 相对路径，如 /piture/1.jpg；空则仅用 coverClass */
        String coverImage,
        /** 侧栏/卡片分类路径文案 */
        String categoryPath,
        int salesCount,
        int ratingPercent,
        boolean selfOperated,
        boolean logisticsBadge,
        String promoLine,
        String footerPromo) {

    /** 兼容缺省字段的旧 JSON */
    public MallProductItem {
        if (categoryPath == null) {
            categoryPath = "";
        }
        if (promoLine == null) {
            promoLine = "";
        }
        if (footerPromo == null) {
            footerPromo = "";
        }
    }
}

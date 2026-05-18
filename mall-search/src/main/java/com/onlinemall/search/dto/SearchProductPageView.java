package com.onlinemall.search.dto;

import com.onlinemall.common.dto.MallProductItem;
import java.util.List;

/** 商品搜索分页结果（与订单分页字段风格一致）。 */
public record SearchProductPageView(
        List<MallProductItem> content, long totalElements, int totalPages, int page, int size) {}

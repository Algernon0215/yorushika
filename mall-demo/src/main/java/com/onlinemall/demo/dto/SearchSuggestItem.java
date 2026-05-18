package com.onlinemall.demo.dto;

/**
 * 与 mall-search 的联想 JSON 字段一致，供首页下拉在无 ES 或请求落到 mall-demo 时使用。
 */
public record SearchSuggestItem(long productId, String text) {}

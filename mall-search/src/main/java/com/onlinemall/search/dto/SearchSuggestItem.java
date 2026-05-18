package com.onlinemall.search.dto;

/** 商品名前缀联想（completion），供下拉展示。 */
public record SearchSuggestItem(long productId, String text) {}

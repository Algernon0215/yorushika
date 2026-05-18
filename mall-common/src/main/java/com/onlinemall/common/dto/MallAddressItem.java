package com.onlinemall.common.dto;

import java.io.Serializable;

/**
 * 收货地址视图（mall-address 与订单地址快照 JSON 一致）。
 *
 * @param defaultAddress 是否为默认地址
 */
public record MallAddressItem(
        Long id,
        Long userId,
        String receiverName,
        String phone,
        String province,
        String city,
        String district,
        String detailLine,
        Boolean defaultAddress)
        implements Serializable {}

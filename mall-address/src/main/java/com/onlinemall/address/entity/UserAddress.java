package com.onlinemall.address.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * user_address 表实体。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Data
public class UserAddress {

    private Long id;
    private Long userId;
    private String receiverName;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detailLine;
    private Integer isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

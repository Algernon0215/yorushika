package com.onlinemall.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/修改地址请求体。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Data
public class AddressUpsertRequest {

    @NotBlank
    @Size(max = 64)
    private String receiverName;

    @NotBlank
    @Size(max = 20)
    private String phone;

    @NotBlank
    @Size(max = 32)
    private String province;

    @NotBlank
    @Size(max = 32)
    private String city;

    @NotBlank
    @Size(max = 32)
    private String district;

    @NotBlank
    @Size(max = 255)
    private String detailLine;

    /** 是否设为默认；新建时若用户尚无地址则强制为默认。 */
    private Boolean defaultAddress;
}

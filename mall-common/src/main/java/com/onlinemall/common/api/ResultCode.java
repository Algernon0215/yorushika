package com.onlinemall.common.api;

import lombok.Getter;

/**
 * ResultCode，属于 mall-common 模块。
 * <p>所属模块：公共模块：统一 API 响应 R、错误码、跨服务 DTO、MQ 消息体。
 */
@Getter
public enum ResultCode {
    SUCCESS(0, "OK"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或令牌无效"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "状态冲突"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(10001, "用户不存在"),
    LOGIN_FAILED(10002, "用户名或密码错误"),
    USER_DISABLED(10003, "账号已禁用"),
    USERNAME_EXISTS(10004, "用户名已存在"),
    PRODUCT_OFF_SHELF(20001, "商品已下架"),
    STOCK_NOT_ENOUGH(30001, "库存不足"),
    /** 支付单不存在（mall-payment） */
    PAY_ORDER_NOT_FOUND(40002, "支付单不存在"),
    /**
     * 业务方法：ORDER_CANNOT_PAY。
     */
    ORDER_CANNOT_PAY(40001, "订单状态不允许支付");

    private final int code;
    private final String message;

    /**
     * 业务方法：ResultCode。
     */
    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}

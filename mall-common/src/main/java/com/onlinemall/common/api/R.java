package com.onlinemall.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 REST 接口响应封装类，供各微服务 Controller 返回 JSON。
 * <p>泛型 {@code T} 表示业务数据载荷；成功时 {@code code} 与 {@link ResultCode#SUCCESS} 一致。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> {

    private int code;
    private String message;
    private T data;

    /**
     * 构造成功响应 R。
     */
    public static <T> R<T> ok(T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /** 构造无 data 的成功响应。 */
    public static <T> R<T> ok() {
        return ok(null);
    }

    /**
     * 构造失败响应 R。
     */
    public static <T> R<T> fail(ResultCode resultCode) {
        return new R<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /** 按自定义错误码与文案构造失败响应。 */
    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null);
    }
}

package com.onlinemall.common.exception;

import com.onlinemall.common.api.ResultCode;
import lombok.Getter;

/**
 * BusinessException，属于 mall-common 模块。
 * <p>所属模块：公共模块：统一 API 响应 R、错误码、跨服务 DTO、MQ 消息体。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    /**
     * 构造 BusinessException，注入依赖或初始化组件。
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    /**
     * 业务方法：BusinessException。
     */
    public BusinessException(ResultCode resultCode, String detailMessage) {
        super(detailMessage);
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}

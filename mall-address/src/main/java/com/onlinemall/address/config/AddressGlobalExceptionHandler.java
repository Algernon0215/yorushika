package com.onlinemall.address.config;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.exception.BusinessException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 地址服务全局异常 → 统一 R 错误体。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Slf4j
@RestControllerAdvice
public class AddressGlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleBusiness。
     */
    public R<Void> handleBusiness(BusinessException e) {
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleValidation。
     */
    public R<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg =
                e.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getDefaultMessage)
                        .collect(Collectors.joining("; "));
        return R.fail(ResultCode.BAD_REQUEST.getCode(), msg);
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleDataAccess。
     */
    public R<Void> handleDataAccess(DataAccessException e) {
        log.error("mall-address 数据库异常（常见原因：未执行 sql/mall_address.sql 建表，或连错库）", e);
        return R.fail(
                ResultCode.INTERNAL_ERROR.getCode(),
                "数据库错误：请确认已在库 mall_address 中执行 sql/mall_address.sql（含 CREATE TABLE user_address）。详情："
                        + e.getMostSpecificCause().getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleOther。
     */
    public R<Void> handleOther(Exception e) {
        log.error("mall-address 未捕获异常", e);
        return R.fail(
                ResultCode.INTERNAL_ERROR.getCode(),
                "服务异常：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
    }
}
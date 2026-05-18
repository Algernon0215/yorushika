package com.onlinemall.payment.config;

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
 * 全局异常处理，将异常转换为 R 统一 JSON。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Slf4j
@RestControllerAdvice
public class PaymentGlobalExceptionHandler {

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
        log.error(
                "mall-payment 数据库异常（常见：未执行 sql/mall_payment_add_address_snapshot.sql 导致缺列 address_snapshot_json）",
                e);
        return R.fail(
                ResultCode.INTERNAL_ERROR.getCode(),
                "数据库错误：请确认已执行 sql/mall_payment.sql 与 sql/mall_payment_add_address_snapshot.sql。详情："
                        + e.getMostSpecificCause().getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleOther。
     */
    public R<Void> handleOther(Exception e) {
        log.error("mall-payment 未捕获异常", e);
        return R.fail(
                ResultCode.INTERNAL_ERROR.getCode(),
                "服务异常：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
    }
}

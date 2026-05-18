package com.onlinemall.search.config;

import com.onlinemall.common.api.R;
import com.onlinemall.common.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理，将异常转换为 R 统一 JSON。
 * <p>所属模块：搜索服务：Elasticsearch 商品检索与联想、全量重建索引。
 */
@RestControllerAdvice
public class SearchGlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    /**
     * 业务方法：handleBusiness。
     */
    public R<Void> handleBusiness(BusinessException e) {
        return R.fail(e.getCode(), e.getMessage());
    }
}

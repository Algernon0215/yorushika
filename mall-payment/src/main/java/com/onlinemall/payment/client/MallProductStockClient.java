package com.onlinemall.payment.client;

import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.StockDecreaseRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 与 mall-cart 调 mall-product 的 Feign 写法一致：{@code path="/api/product"} + {@code /internal/...}，
 * 避免部分环境下 {@code path} 含多级目录时解析出的 URL 与下游不匹配导致 404。
 */
@FeignClient(name = "mall-product", contextId = "paymentMallProductStock", path = "/api/product")
public interface MallProductStockClient {

    @PostMapping("/internal/inventory/decrease")
    R<Void> decreaseStock(
            @RequestHeader("X-Mall-Product-Internal") String secret, @RequestBody StockDecreaseRequest request);
}

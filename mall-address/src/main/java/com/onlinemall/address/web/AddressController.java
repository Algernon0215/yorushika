package com.onlinemall.address.web;

import com.onlinemall.address.config.AddressAuthInterceptor;
import com.onlinemall.address.dto.AddressUpsertRequest;
import com.onlinemall.address.service.AddressService;
import com.onlinemall.common.api.R;
import com.onlinemall.common.dto.MallAddressItem;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端收货地址 REST：/api/address，须 JWT。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
@Slf4j
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    /**
     * 查询  列表。
     */
    public R<List<MallAddressItem>> list(@RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId) {
        log.info("GET /api/address list userId={}", userId);
        return R.ok(addressService.list(userId));
    }

    /** 供 mall-payment 创建订单时拉取：有默认用默认，否则用最新一条；无地址时 data 为 null。 */
    @GetMapping("/default")
    /**
     * 获取 Default 配置或属性。
     */
    public R<MallAddressItem> getDefault(@RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId) {
        log.debug("GET /api/address/default userId={}", userId);
        return R.ok(addressService.getDefaultOrLatest(userId));
    }

    /**
     * HTTP POST 接口：RequestAttribute。
     */
    @PostMapping
    public R<MallAddressItem> create(
            @RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId,
            @Valid @RequestBody AddressUpsertRequest request) {
        log.info("POST /api/address create userId={} receiver={}", userId, request.getReceiverName());
        return R.ok(addressService.create(userId, request));
    }

    /**
     * HTTP PUT 接口：RequestAttribute。
     */
    @PutMapping("/{id}")
    public R<MallAddressItem> update(
            @RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId,
            @PathVariable long id,
            @Valid @RequestBody AddressUpsertRequest request) {
        return R.ok(addressService.update(userId, id, request));
    }

    /**
     * HTTP DELETE 接口：RequestAttribute。
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId, @PathVariable long id) {
        addressService.delete(userId, id);
        return R.ok();
    }

    @PutMapping("/{id}/default")
    public R<Void> setDefault(
            @RequestAttribute(AddressAuthInterceptor.LOGIN_USER_ID) Long userId, @PathVariable long id) {
        addressService.setDefault(userId, id);
        return R.ok();
    }
}

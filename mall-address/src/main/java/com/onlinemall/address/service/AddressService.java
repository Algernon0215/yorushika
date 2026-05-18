package com.onlinemall.address.service;

import com.onlinemall.address.dto.AddressUpsertRequest;
import com.onlinemall.address.entity.UserAddress;
import com.onlinemall.address.mapper.UserAddressMapper;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallAddressItem;
import com.onlinemall.common.exception.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 地址业务：列表、默认地址、增删改、设默认。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Service
@RequiredArgsConstructor
public class AddressService {

    private final UserAddressMapper userAddressMapper;

    /**
     * 查询  列表。
     */
    public List<MallAddressItem> list(long userId) {
        return userAddressMapper.listByUserId(userId).stream().map(AddressService::toItem).toList();
    }

    /** 默认地址：优先 is_default=1，否则取最新一条。 */
    public MallAddressItem getDefaultOrLatest(long userId) {
        List<UserAddress> rows = userAddressMapper.listByUserId(userId);
        if (rows.isEmpty()) {
            return null;
        }
        return rows.stream()
                .filter(r -> r.getIsDefault() != null && r.getIsDefault() == 1)
                .findFirst()
                .or(() -> rows.stream().findFirst())
                .map(AddressService::toItem)
                .orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    /**
     * 创建/新增 资源。
     */
    public MallAddressItem create(long userId, AddressUpsertRequest req) {
        int n = userAddressMapper.countByUserId(userId);
        boolean asDefault = Boolean.TRUE.equals(req.getDefaultAddress()) || n == 0;
        if (asDefault) {
            userAddressMapper.clearDefaultForUser(userId);
        }
        UserAddress row = new UserAddress();
        row.setUserId(userId);
        row.setReceiverName(trim(req.getReceiverName()));
        row.setPhone(trim(req.getPhone()));
        row.setProvince(trim(req.getProvince()));
        row.setCity(trim(req.getCity()));
        row.setDistrict(trim(req.getDistrict()));
        row.setDetailLine(trim(req.getDetailLine()));
        row.setIsDefault(asDefault ? 1 : 0);
        userAddressMapper.insert(row);
        return toItem(userAddressMapper.findByIdAndUser(row.getId(), userId));
    }

    @Transactional(rollbackFor = Exception.class)
    /**
     * 更新 。
     */
    public MallAddressItem update(long userId, long id, AddressUpsertRequest req) {
        UserAddress existing = userAddressMapper.findByIdAndUser(id, userId);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (Boolean.TRUE.equals(req.getDefaultAddress())) {
            userAddressMapper.clearDefaultForUser(userId);
            existing.setIsDefault(1);
        } else if (Boolean.FALSE.equals(req.getDefaultAddress())) {
            existing.setIsDefault(0);
        }
        existing.setReceiverName(trim(req.getReceiverName()));
        existing.setPhone(trim(req.getPhone()));
        existing.setProvince(trim(req.getProvince()));
        existing.setCity(trim(req.getCity()));
        existing.setDistrict(trim(req.getDistrict()));
        existing.setDetailLine(trim(req.getDetailLine()));
        userAddressMapper.updateByIdAndUser(existing);
        return toItem(userAddressMapper.findByIdAndUser(id, userId));
    }

    @Transactional(rollbackFor = Exception.class)
    /**
     * 删除 资源。
     */
    public void delete(long userId, long id) {
        UserAddress existing = userAddressMapper.findByIdAndUser(id, userId);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        boolean wasDefault = existing.getIsDefault() != null && existing.getIsDefault() == 1;
        userAddressMapper.deleteByIdAndUser(id, userId);
        if (wasDefault) {
            List<UserAddress> left = userAddressMapper.listByUserId(userId);
            if (!left.isEmpty()) {
                UserAddress first = left.get(0);
                userAddressMapper.clearDefaultForUser(userId);
                userAddressMapper.setDefault(first.getId(), userId);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    /**
     * 设置 Default。
     */
    public void setDefault(long userId, long id) {
        UserAddress existing = userAddressMapper.findByIdAndUser(id, userId);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        userAddressMapper.clearDefaultForUser(userId);
        userAddressMapper.setDefault(id, userId);
    }

    /**
     * 业务方法：trim。
     */
    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * 转换为 Item。
     */
    private static MallAddressItem toItem(UserAddress r) {
        if (r == null) {
            return null;
        }
        return new MallAddressItem(
                r.getId(),
                r.getUserId(),
                r.getReceiverName(),
                r.getPhone(),
                r.getProvince(),
                r.getCity(),
                r.getDistrict(),
                r.getDetailLine(),
                r.getIsDefault() != null && r.getIsDefault() == 1);
    }
}

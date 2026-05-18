package com.onlinemall.payment.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.MallAddressItem;
import com.onlinemall.common.exception.BusinessException;
import com.onlinemall.payment.client.MallAddressClient;
import com.onlinemall.payment.client.MallCartClient;
import com.onlinemall.payment.client.RemoteCartLine;
import com.onlinemall.common.messaging.OrderCreatedEvent;
import com.onlinemall.payment.dto.PaymentOrderPageView;
import com.onlinemall.payment.dto.PaymentOrderView;
import com.onlinemall.payment.entity.PayOrder;
import com.onlinemall.payment.mapper.PayOrderMapper;
import com.onlinemall.payment.messaging.OrderCreatedEventPublisher;
import com.onlinemall.payment.messaging.PayOrderTimeoutPublisher;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 支付单业务：创建待支付、假支付、列表分页、超时置 EXPIRED。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_EXPIRED = "EXPIRED";

    private final PayOrderMapper payOrderMapper;
    private final MallCartClient mallCartClient;
    private final MallAddressClient mallAddressClient;
    private final ObjectMapper objectMapper;
    private final OrderCreatedEventPublisher orderCreatedEventPublisher;
    private final PayOrderTimeoutPublisher payOrderTimeoutPublisher;
    private final PaymentGlobalTxService paymentGlobalTxService;

    /**
     * 查询当前用户的支付单列表。
     */
    public List<PaymentOrderView> listMyOrders(long userId) {
        return payOrderMapper.listByUserId(userId).stream().map(this::toView).toList();
    }

    /**
     * 分页查询当前用户支付单；{@code status} 为 null 或 {@code ALL} 表示不限状态。
     * {@code months} 为 null 或 ≤0 表示不按创建时间截断；否则仅查最近 {@code months} 个月内创建的订单。
     */
    public PaymentOrderPageView listMyOrdersPage(
            long userId, int page, int size, String status, String q, Integer months) {
        int p = Math.max(1, page);
        int s = Math.min(50, Math.max(1, size));
        String statusFilter = normalizeStatusFilter(status);
        String keyword = normalizeKeyword(q);
        LocalDateTime createdAfter = null;
        if (months != null && months > 0) {
            createdAfter = LocalDateTime.now().minusMonths(months.longValue());
        }
        long total = payOrderMapper.countFiltered(userId, statusFilter, keyword, createdAfter);
        int offset = (p - 1) * s;
        var rows = payOrderMapper.listFilteredPage(userId, statusFilter, keyword, createdAfter, offset, s);
        int totalPages = total == 0 ? 0 : (int) Math.ceil(total / (double) s);
        return new PaymentOrderPageView(rows.stream().map(this::toView).toList(), total, totalPages, p, s);
    }

    /** 将查询参数 status 规范为 PENDING/PAID/EXPIRED，或 null 表示不限。 */
    private static String normalizeStatusFilter(String status) {
        if (status == null) {
            return null;
        }
        String t = status.trim();
        if (t.isEmpty() || "ALL".equalsIgnoreCase(t)) {
            return null;
        }
        if (STATUS_PENDING.equalsIgnoreCase(t) || STATUS_PAID.equalsIgnoreCase(t) || STATUS_EXPIRED.equalsIgnoreCase(t)) {
            return t.toUpperCase();
        }
        return null;
    }

    /**
     * 规范化 Keyword 入参。
     */
    private static String normalizeKeyword(String q) {
        if (q == null) {
            return null;
        }
        String t = q.trim();
        return t.isEmpty() ? null : t;
    }

    /** 根据当前用户购物车创建待支付单（金额以购物车快照为准）。 */
    @Transactional(rollbackFor = Exception.class)
    /**
     * 根据当前用户购物车创建待支付单。
     */
    public PaymentOrderView createFromCart(long userId, String authorization) {
        List<RemoteCartLine> lines =
                mergeRemoteCartLines(materializeCartLines(fetchCartLines(authorization)));
        if (lines.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车为空，无法发起支付");
        }
        BigDecimal amount = BigDecimal.ZERO;
        for (RemoteCartLine line : lines) {
            BigDecimal lineTotal = line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
            amount = amount.add(lineTotal);
        }
        String snapshotJson;
        try {
            snapshotJson = objectMapper.writeValueAsString(lines);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("购物车快照序列化失败", e);
        }
        MallAddressItem addr = fetchDefaultAddress(authorization);
        if (addr == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请先在用户中心添加收货地址");
        }
        String addressSnapshotJson;
        try {
            addressSnapshotJson = objectMapper.writeValueAsString(addr);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("地址快照序列化失败", e);
        }
        PayOrder row = new PayOrder();
        row.setUserId(userId);
        row.setAmount(amount);
        row.setCurrency("CNY");
        row.setStatus(STATUS_PENDING);
        row.setCartSnapshotJson(snapshotJson);
        row.setAddressSnapshotJson(addressSnapshotJson);
        row.setOutTradeNo("MOCK-" + UUID.randomUUID().toString().replace("-", ""));
        payOrderMapper.insert(row);
        log.info(
                "已创建待支付单 id={} userId={} amount={} lines={}",
                row.getId(),
                userId,
                amount,
                lines.size());
        publishOrderCreatedAfterCommit(row);
        return toView(row);
    }

    /** 事务提交后再发 MQ（订单已创建广播 + 待支付超时关单调度），避免消费者先于 DB 提交。 */
    private void publishOrderCreatedAfterCommit(PayOrder row) {
        Long id = row.getId();
        Long uid = row.getUserId();
        if (id == null || uid == null) {
            log.warn("skip OrderCreatedEvent: missing id after insert");
            return;
        }
        String out = row.getOutTradeNo();
        String amount = row.getAmount() != null ? row.getAmount().toPlainString() : "0";
        String currency = row.getCurrency() != null ? row.getCurrency() : "CNY";
        OrderCreatedEvent event = new OrderCreatedEvent(uid, id, out, amount, currency);
        Runnable publish = () -> {
            try {
                orderCreatedEventPublisher.publish(event);
            } catch (Exception e) {
                log.error("OrderCreatedEvent publish failed orderId={} userId={}", id, uid, e);
            }
            try {
                payOrderTimeoutPublisher.schedule(id, uid);
            } catch (Exception e) {
                log.error("PayOrderTimeout schedule failed orderId={} userId={}", id, uid, e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            publish.run();
                        }
                    });
        } else {
            publish.run();
        }
    }

    /**
     * 假支付：Seata AT 全局事务内扣库存 + 置 PAID；成功后尽力清空购物车（不参与全局事务，避免 Feign 失败拖垮支付）。
     */
    public PaymentOrderView mockPay(long userId, long orderId, String authorization) {
        PayOrder order = payOrderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.PAY_ORDER_NOT_FOUND);
        }
        if (order.getUserId() == null || userId != order.getUserId()) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (STATUS_PAID.equals(order.getStatus())) {
            return toView(order);
        }
        if (STATUS_EXPIRED.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_PAY, "订单已超时关闭，请重新下单");
        }
        if (!STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_PAY);
        }
        log.info("开始 mock 支付 userId={} orderId={} amount={}", userId, orderId, order.getAmount());
        List<RemoteCartLine> cartLines =
                mergeRemoteCartLines(
                        materializeCartLines(parseCartSnapshot(order.getCartSnapshotJson())));
        if (cartLines.isEmpty()) {
            throw new BusinessException(
                    ResultCode.BAD_REQUEST,
                    "支付单购物车快照无效或为空，无法扣减库存，请返回购物车重新结算");
        }
        PaymentOrderView view =
                paymentGlobalTxService.mockPayDecreaseStockAndMarkPaid(userId, orderId, cartLines);
        log.info(
                "mockPay 全局事务已提交 orderId={} userId={} productLines={}",
                orderId,
                userId,
                cartLines.stream().map(l -> l.productId() + "x" + l.quantity()).collect(Collectors.joining(",")));
        try {
            mallCartClient.clearCart(authorization);
        } catch (Exception e) {
            log.warn("支付单已置 PAID，清空购物车失败 userId={} orderId={}", userId, orderId, e);
        }
        PayOrder paid = payOrderMapper.findById(orderId);
        return paid != null ? toView(paid) : view;
    }

    /**
     * 返回过滤器/组件的执行顺序（越小越优先）。
     */
    public PaymentOrderView getOrder(long userId, long orderId) {
        PayOrder order = payOrderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.PAY_ORDER_NOT_FOUND);
        }
        if (order.getUserId() == null || userId != order.getUserId()) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return toView(order);
    }

    /** 当前用户删除自己的支付单（物理删除，不可恢复）。 */
    @Transactional(rollbackFor = Exception.class)
    /**
     * 删除 MyOrder。
     */
    public void deleteMyOrder(long userId, long orderId) {
        PayOrder order = payOrderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.PAY_ORDER_NOT_FOUND);
        }
        if (order.getUserId() == null || userId != order.getUserId()) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        int n = payOrderMapper.deleteByIdAndUserId(orderId, userId);
        if (n == 0) {
            throw new BusinessException(ResultCode.PAY_ORDER_NOT_FOUND);
        }
        log.info("用户删除支付单 userId={} orderId={}", userId, orderId);
    }

    /**
     * 超时关单：由 RabbitMQ 死信消费者调用；仅当订单仍为 {@link #STATUS_PENDING} 且归属用户一致时置为
     * {@link #STATUS_EXPIRED}。
     */
    @Transactional(rollbackFor = Exception.class)
    /**
     * 业务方法：expireOrderIfPending。
     */
    public void expireOrderIfPending(long orderId, long userId) {
        int n = payOrderMapper.updateExpireIfPending(orderId, userId);
        if (n > 0) {
            log.info("支付单超时关单 orderId={} userId={}", orderId, userId);
        } else {
            log.debug("skip expire (not PENDING or wrong user) orderId={} userId={}", orderId, userId);
        }
    }

    /** 将 Feign/动态代理返回的快照行物化为普通 record，避免序列化/反序列化丢字段。 */
    private List<RemoteCartLine> materializeCartLines(List<RemoteCartLine> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<RemoteCartLine> out = new ArrayList<>(lines.size());
        for (RemoteCartLine l : lines) {
            if (l == null) {
                continue;
            }
            out.add(
                    new RemoteCartLine(
                            l.productId(),
                            l.productName() != null ? l.productName() : "",
                            l.unitPrice() != null ? l.unitPrice() : BigDecimal.ZERO,
                            l.quantity()));
        }
        return out;
    }

    /** 同一商品多行时合并数量，与购物车领域模型一致，并保证扣减总量正确。 */
    private List<RemoteCartLine> mergeRemoteCartLines(List<RemoteCartLine> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        Map<Long, List<RemoteCartLine>> byId =
                raw.stream()
                        .filter(l -> l != null && l.productId() > 0 && l.quantity() > 0)
                        .collect(Collectors.groupingBy(RemoteCartLine::productId, LinkedHashMap::new, Collectors.toList()));
        List<RemoteCartLine> out = new ArrayList<>(byId.size());
        for (Map.Entry<Long, List<RemoteCartLine>> e : byId.entrySet()) {
            List<RemoteCartLine> group = e.getValue();
            RemoteCartLine first = group.get(0);
            int totalQty = group.stream().mapToInt(RemoteCartLine::quantity).sum();
            out.add(
                    new RemoteCartLine(
                            e.getKey(),
                            first.productName() != null ? first.productName() : "",
                            first.unitPrice() != null ? first.unitPrice() : BigDecimal.ZERO,
                            totalQty));
        }
        return out;
    }

    /**
     * 业务方法：parseCartSnapshot。
     */
    private List<RemoteCartLine> parseCartSnapshot(String json) {
        if (json == null || json.isBlank()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "支付单缺少购物车快照，无法扣减库存");
        }
        try {
            List<RemoteCartLine> list =
                    objectMapper.readValue(json, new TypeReference<List<RemoteCartLine>>() {});
            return list != null ? list : List.of();
        } catch (Exception e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车快照解析失败: " + e.getMessage());
        }
    }

    /**
     * 业务方法：fetchDefaultAddress。
     */
    private MallAddressItem fetchDefaultAddress(String authorization) {
        try {
            R<MallAddressItem> r = mallAddressClient.getDefault(authorization);
            if (r == null || r.getCode() != ResultCode.SUCCESS.getCode()) {
                String detail =
                        r != null && r.getMessage() != null && !r.getMessage().isBlank()
                                ? r.getMessage()
                                : "未知错误";
                throw new BusinessException(
                        ResultCode.BAD_REQUEST, "地址服务返回异常，无法创建订单：" + detail);
            }
            return r.getData();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "地址服务不可用: " + e.getMessage());
        }
    }

    /**
     * 业务方法：fetchCartLines。
     */
    private List<RemoteCartLine> fetchCartLines(String authorization) {
        try {
            R<List<RemoteCartLine>> r = mallCartClient.getCart(authorization);
            if (r == null || r.getCode() != ResultCode.SUCCESS.getCode()) {
                String detail =
                        r != null && r.getMessage() != null && !r.getMessage().isBlank()
                                ? r.getMessage()
                                : "未知错误";
                throw new BusinessException(ResultCode.BAD_REQUEST, "无法读取购物车：" + detail);
            }
            List<RemoteCartLine> data = r.getData();
            return data != null ? data : List.of();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车服务不可用: " + e.getMessage());
        }
    }

    /**
     * 将实体转换为对外展示的视图对象。
     */
    private PaymentOrderView toView(PayOrder o) {
        return new PaymentOrderView(
                o.getId(),
                o.getOutTradeNo(),
                o.getAmount(),
                o.getCurrency(),
                o.getStatus(),
                o.getPaidAt(),
                o.getCreatedAt(),
                summarizeShipTo(o.getAddressSnapshotJson()));
    }

    /**
     * 业务方法：summarizeShipTo。
     */
    private String summarizeShipTo(String json) {
        if (json == null || json.isBlank()) {
            return "";
        }
        try {
            MallAddressItem a = objectMapper.readValue(json, MallAddressItem.class);
            String phone = a.phone() == null ? "" : a.phone();
            String masked = phone.isBlank() ? "" : maskPhone(phone);
            return nullToEmpty(a.receiverName())
                    + " "
                    + masked
                    + " · "
                    + nullToEmpty(a.province())
                    + nullToEmpty(a.city())
                    + nullToEmpty(a.district())
                    + nullToEmpty(a.detailLine());
        } catch (Exception e) {
            log.debug("parse address snapshot failed: {}", e.getMessage());
            return "";
        }
    }

    /**
     * 业务方法：nullToEmpty。
     */
    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    /**
     * 业务方法：maskPhone。
     */
    private static String maskPhone(String phone) {
        if (phone == null) {
            return "";
        }
        String p = phone.trim();
        if (p.length() >= 11) {
            return p.substring(0, 3) + "****" + p.substring(7);
        }
        if (p.length() >= 7) {
            return p.substring(0, 3) + "****" + p.substring(p.length() - 2);
        }
        return p;
    }
}

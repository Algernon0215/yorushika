package com.onlinemall.payment.service;

import com.onlinemall.common.api.R;
import com.onlinemall.common.api.ResultCode;
import com.onlinemall.common.dto.StockDecreaseLine;
import com.onlinemall.common.dto.StockDecreaseRequest;
import com.onlinemall.common.exception.BusinessException;
import com.onlinemall.payment.client.MallProductStockClient;
import com.onlinemall.payment.client.RemoteCartLine;
import com.onlinemall.payment.config.MallPaymentClientProperties;
import com.onlinemall.payment.dto.PaymentOrderView;
import com.onlinemall.payment.entity.PayOrder;
import com.onlinemall.payment.mapper.PayOrderMapper;
import io.seata.spring.annotation.GlobalTransactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Seata 全局事务入口（AT）：假支付时「扣减 mall-product 库存 + 更新 mall_payment 订单为 PAID」同一全局事务，
 * 任一步失败则通过 undo_log 回滚两库。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentGlobalTxService {

    private final PayOrderMapper payOrderMapper;
    private final MallProductStockClient mallProductStockClient;
    private final MallPaymentClientProperties paymentClientProperties;

    @GlobalTransactional(name = "mock-pay-decrease-stock", rollbackFor = Exception.class)
    public PaymentOrderView mockPayDecreaseStockAndMarkPaid(
            long userId, long orderId, List<RemoteCartLine> cartLines) {
        log.info(
                "Seata global tx start mockPay orderId={} userId={} lines={}",
                orderId,
                userId,
                cartLines.stream().map(l -> l.productId() + "x" + l.quantity()).collect(Collectors.joining(",")));
        decreaseProductStock(cartLines);
        int n = payOrderMapper.updatePaidIfPending(orderId, userId, PaymentService.STATUS_PAID, LocalDateTime.now());
        if (n == 0) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_PAY);
        }
        PayOrder paid = payOrderMapper.findById(orderId);
        log.info("Seata global tx branch ok mockPay orderId={} userId={}", orderId, userId);
        return toView(paid);
    }

    /**
     * 业务方法：decreaseProductStock。
     */
    private void decreaseProductStock(List<RemoteCartLine> lines) {
        List<StockDecreaseLine> dec =
                lines.stream().map(l -> new StockDecreaseLine(l.productId(), l.quantity())).toList();
        StockDecreaseRequest req = new StockDecreaseRequest(dec);
        String secret = paymentClientProperties.getProductInternalSecret();
        try {
            R<Void> r = mallProductStockClient.decreaseStock(secret, req);
            if (r == null || r.getCode() != ResultCode.SUCCESS.getCode()) {
                String m = r != null && r.getMessage() != null ? r.getMessage() : "未知错误";
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH, "扣减库存失败：" + m);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("调用 mall-product 扣库存异常", e);
            throw new BusinessException(
                    ResultCode.BAD_REQUEST, "商品服务不可用，无法完成支付: " + e.getMessage());
        }
    }

    /**
     * 将实体转换为对外展示的视图对象。
     */
    private static PaymentOrderView toView(PayOrder o) {
        return new PaymentOrderView(
                o.getId(),
                o.getOutTradeNo(),
                o.getAmount(),
                o.getCurrency(),
                o.getStatus(),
                o.getPaidAt(),
                o.getCreatedAt(),
                "");
    }
}

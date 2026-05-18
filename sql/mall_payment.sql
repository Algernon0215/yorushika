-- =============================================================================
-- 假支付独立库 mall_payment（与 mall / mall_product 分离）
-- =============================================================================

CREATE DATABASE IF NOT EXISTS mall_payment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mall_payment;

CREATE TABLE IF NOT EXISTS pay_order (
    id                  BIGINT         NOT NULL AUTO_INCREMENT,
    user_id             BIGINT         NOT NULL COMMENT 'mall-auth 用户 id',
    amount              DECIMAL(14, 2) NOT NULL COMMENT '应付金额（与购物车快照一致）',
    currency            VARCHAR(8)     NOT NULL DEFAULT 'CNY',
    status              VARCHAR(16)    NOT NULL COMMENT 'PENDING 待支付 / PAID 已支付 / EXPIRED 超时未支付关闭',
    cart_snapshot_json      TEXT           NOT NULL COMMENT '创建支付单时的购物车行 JSON',
    address_snapshot_json   TEXT           NULL COMMENT '创建支付单时从 mall-address 拉取的默认地址 JSON',
    out_trade_no            VARCHAR(64)    NOT NULL COMMENT '演示商户单号',
    paid_at             DATETIME       NULL,
    created_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pay_order_out_trade_no (out_trade_no),
    KEY idx_pay_order_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

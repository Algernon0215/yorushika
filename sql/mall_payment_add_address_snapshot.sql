-- 已有 mall_payment 库时执行：为支付单增加下单时收货地址快照。
-- 若未执行本脚本，pay_order 无 address_snapshot_json 列，创建支付单 INSERT 会失败（此前多为 HTTP 500）。
USE mall_payment;

ALTER TABLE pay_order
    ADD COLUMN address_snapshot_json TEXT NULL COMMENT '创建支付单时从 mall-address 拉取的默认地址 JSON' AFTER cart_snapshot_json;

-- =============================================================================
-- 商品库存表（关联 mall_product）。可单独在已有 mall_product 库上执行。
-- 若旧库 mall_product 仍有 stock 列：请先执行 sql/mall_product_drop_stock_column.sql
-- 中的「同步」段再 DROP，或整段执行该迁移脚本。
-- =============================================================================

USE mall_product;

CREATE TABLE IF NOT EXISTS mall_product_inventory (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    product_id          BIGINT       NOT NULL COMMENT '关联 mall_product.id',
    available_quantity  INT          NOT NULL DEFAULT 0 COMMENT '可售数量',
    locked_quantity     INT          NOT NULL DEFAULT 0 COMMENT '锁定数量（下单未支付等，演示可填 0）',
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_mall_product_inventory_product (product_id),
    CONSTRAINT fk_mall_product_inventory_product
        FOREIGN KEY (product_id) REFERENCES mall_product (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO mall_product_inventory (product_id, available_quantity, locked_quantity) VALUES
    (1, 200, 0),
    (2, 150, 0),
    (3, 300, 0),
    (4, 500, 0),
    (5, 120, 0),
    (6, 80, 0),
    (7, 90, 0),
    (8, 60, 0)
ON DUPLICATE KEY UPDATE
    available_quantity = VALUES(available_quantity);

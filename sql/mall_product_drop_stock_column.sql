-- =============================================================================
-- 从 mall_product 删除 stock 列，并把存量同步到 mall_product_inventory。
-- 仅适用于「旧库 mall_product 仍存在 stock 列」；新库请直接执行 mall_product.sql。
-- 须已存在 mall_product_inventory 表（先执行 sql/mall_product_inventory.sql 的建表段）。
-- =============================================================================

USE mall_product;

INSERT INTO mall_product_inventory (product_id, available_quantity, locked_quantity)
SELECT id, stock, 0
FROM mall_product
ON DUPLICATE KEY UPDATE available_quantity = VALUES(available_quantity);

ALTER TABLE mall_product DROP COLUMN stock;

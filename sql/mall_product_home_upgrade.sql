-- =============================================================================
-- 旧库「单表 mall_product 含营销列」→ 拆出 mall_product_profile 的升级脚本。
-- 新库请直接执行 sql/mall_product.sql（已含 profile 表与数据）。
-- 步骤：1) 建 profile 表  2) 拷贝数据  3) 从 mall_product 删除已迁出列（逐条执行，列已删则跳过）
-- =============================================================================

USE mall_product;

-- 见 sql/mall_product_split_to_profile.sql：CREATE TABLE + INSERT ... SELECT + ALTER DROP COLUMN

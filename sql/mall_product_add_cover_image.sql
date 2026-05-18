-- =============================================================================
-- 说明
-- 1) 报错 1146「表不存在」：多半是只执行了本文件里的 ALTER，而库里还没有 mall_product 表。
--    解决：直接执行本文件全文（内含建库、建表、插入 8 条含 cover_image），或与 sql/mall_product.sql 二选一执行即可。
-- 2) 已有旧表、仅缺 cover_image 列：注释掉下面「建表 + 插入」整段，只保留 ALTER + UPDATE。
-- 可售数量在 mall_product_inventory，不在 mall_product。
-- =============================================================================

CREATE DATABASE IF NOT EXISTS mall_product DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mall_product;

CREATE TABLE IF NOT EXISTS mall_product (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(200) NOT NULL,
    price        DECIMAL(12, 2) NOT NULL,
    tag          VARCHAR(64)  NOT NULL DEFAULT '',
    cover_class  VARCHAR(64)  NOT NULL DEFAULT 'cover-a',
    cover_image  VARCHAR(512) NOT NULL DEFAULT '' COMMENT '封面图路径，如 /piture/1.jpg',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_mall_product_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO mall_product (id, name, price, tag, cover_class, cover_image, status) VALUES
    (1, '无线降噪耳机', 399.00, '数码', 'cover-a', '/piture/1.jpg', 1),
    (2, '机械键盘 87 键', 269.00, '外设', 'cover-b', '/piture/2.jpg', 1),
    (3, '便携保温杯 500ml', 89.00, '生活', 'cover-c', '/piture/3.jpg', 1),
    (4, '纯棉圆领 T 恤', 59.00, '服饰', 'cover-d', '/piture/4.jpg', 1),
    (5, '智能手环 运动版', 199.00, '穿戴', 'cover-e', '/piture/5.jpg', 1),
    (6, '坚果礼盒 1kg', 128.00, '食品', 'cover-f', '/piture/6.jpg', 1),
    (7, '台灯 护眼可调光', 149.00, '家居', 'cover-g', '/piture/7.jpg', 1),
    (8, '行李箱 20 寸', 319.00, '出行', 'cover-h', '/piture/8.jpg', 1)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    price = VALUES(price),
    tag = VALUES(tag),
    cover_class = VALUES(cover_class),
    cover_image = VALUES(cover_image),
    status = VALUES(status);

CREATE TABLE IF NOT EXISTS mall_product_inventory (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    product_id          BIGINT       NOT NULL COMMENT '关联 mall_product.id',
    available_quantity  INT          NOT NULL DEFAULT 0 COMMENT '可售数量',
    locked_quantity     INT          NOT NULL DEFAULT 0 COMMENT '锁定数量',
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
    (1, 200, 0), (2, 150, 0), (3, 300, 0), (4, 500, 0),
    (5, 120, 0), (6, 80, 0), (7, 90, 0), (8, 60, 0)
ON DUPLICATE KEY UPDATE available_quantity = VALUES(available_quantity);

-- 统一按 id 绑定 piture 下 1.jpg～8.jpg（与 INSERT 一致，可重复执行）
UPDATE mall_product SET cover_image = CONCAT('/piture/', id, '.jpg') WHERE id BETWEEN 1 AND 8;

-- ========== 仅「旧表无 cover_image」时使用（新库不要取消注释）==========
-- ALTER TABLE mall_product
--     ADD COLUMN cover_image VARCHAR(512) NOT NULL DEFAULT '' COMMENT '封面图路径，如 /piture/1.jpg' AFTER cover_class;
-- UPDATE mall_product SET cover_image = CONCAT('/piture/', id, '.jpg') WHERE id BETWEEN 1 AND 8;

-- =============================================================================
-- 将 mall_product 中的展示/营销列迁到 mall_product_profile（已有库升级）
-- 1) 先执行本文件 CREATE + INSERT
-- 2) 确认数据无误后，再执行下方 ALTER DROP（列不存在会报错则跳过该行）
-- =============================================================================

USE mall_product;

CREATE TABLE IF NOT EXISTS mall_product_profile (
    product_id       BIGINT       NOT NULL,
    category_path    VARCHAR(128) NOT NULL DEFAULT '',
    sales_count      INT          NOT NULL DEFAULT 0,
    rating_percent   TINYINT      NOT NULL DEFAULT 99,
    self_operated    TINYINT      NOT NULL DEFAULT 0,
    logistics_badge  TINYINT      NOT NULL DEFAULT 0,
    promo_line       VARCHAR(200) NOT NULL DEFAULT '',
    footer_promo     VARCHAR(200) NOT NULL DEFAULT '',
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (product_id),
    CONSTRAINT fk_mall_product_profile_product
        FOREIGN KEY (product_id) REFERENCES mall_product (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 仅当 mall_product 仍为「宽表」且含下列列时执行（否则请手工 INSERT）
INSERT INTO mall_product_profile (product_id, category_path, sales_count, rating_percent, self_operated, logistics_badge, promo_line, footer_promo)
SELECT id, category_path, sales_count, rating_percent, self_operated, logistics_badge, promo_line, footer_promo
FROM mall_product
ON DUPLICATE KEY UPDATE
    category_path = VALUES(category_path),
    sales_count = VALUES(sales_count),
    rating_percent = VALUES(rating_percent),
    self_operated = VALUES(self_operated),
    logistics_badge = VALUES(logistics_badge),
    promo_line = VALUES(promo_line),
    footer_promo = VALUES(footer_promo);

-- ALTER TABLE mall_product DROP COLUMN category_path;
-- ALTER TABLE mall_product DROP COLUMN sales_count;
-- ALTER TABLE mall_product DROP COLUMN rating_percent;
-- ALTER TABLE mall_product DROP COLUMN self_operated;
-- ALTER TABLE mall_product DROP COLUMN logistics_badge;
-- ALTER TABLE mall_product DROP COLUMN promo_line;
-- ALTER TABLE mall_product DROP COLUMN footer_promo;

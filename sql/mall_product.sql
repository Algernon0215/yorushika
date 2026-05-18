-- =============================================================================
-- 商品中心独立库 mall_product（与 mall 库中的 mall_auth 等表分离）
-- 垂直分表：mall_product（核心） + mall_product_profile（展示/营销） + mall_product_inventory（库存）
-- 首页：mall_home_* + GET /api/product/home
-- =============================================================================

CREATE DATABASE IF NOT EXISTS mall_product DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mall_product;

CREATE TABLE IF NOT EXISTS mall_product (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    name         VARCHAR(200)   NOT NULL,
    price        DECIMAL(12, 2) NOT NULL,
    tag          VARCHAR(64)    NOT NULL DEFAULT '',
    cover_class  VARCHAR(64)    NOT NULL DEFAULT 'cover-a',
    cover_image  VARCHAR(512)   NOT NULL DEFAULT '' COMMENT '封面图路径，如 /piture/1.jpg',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_mall_product_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS mall_product_profile (
    product_id       BIGINT       NOT NULL COMMENT '关联 mall_product.id，一对一',
    category_path    VARCHAR(128) NOT NULL DEFAULT '' COMMENT '侧栏分类展示文案',
    sales_count      INT          NOT NULL DEFAULT 0 COMMENT '已购人数等展示',
    rating_percent   TINYINT      NOT NULL DEFAULT 99 COMMENT '好评率 0-100',
    self_operated    TINYINT      NOT NULL DEFAULT 0 COMMENT '1 显示自营角标',
    logistics_badge  TINYINT      NOT NULL DEFAULT 0 COMMENT '1 显示极速物流角标',
    promo_line       VARCHAR(200) NOT NULL DEFAULT '' COMMENT '价下营销文案',
    footer_promo     VARCHAR(200) NOT NULL DEFAULT '' COMMENT '卡片底部活动条',
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (product_id),
    CONSTRAINT fk_mall_product_profile_product
        FOREIGN KEY (product_id) REFERENCES mall_product (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO mall_product (id, name, price, tag, cover_class, cover_image, status) VALUES
    (1, '无线降噪耳机 主动降噪 长续航', 399.00, '数码', 'cover-a', '/piture/1.jpg', 1),
    (2, '机械键盘 87 键 热插拔 RGB', 269.00, '外设', 'cover-b', '/piture/2.jpg', 1),
    (3, '便携保温杯 500ml 316 不锈钢', 89.00, '生活', 'cover-c', '/piture/3.jpg', 1),
    (4, '纯棉圆领 T 恤 多色可选', 59.00, '服饰', 'cover-d', '/piture/4.jpg', 1),
    (5, '智能手环 运动版 血氧监测', 199.00, '穿戴', 'cover-e', '/piture/5.jpg', 1),
    (6, '坚果礼盒 1kg 混合装', 128.00, '食品', 'cover-f', '/piture/6.jpg', 1),
    (7, '台灯 护眼可调光 AA 级照度', 149.00, '家居', 'cover-g', '/piture/7.jpg', 1),
    (8, '行李箱 20 寸 万向轮', 319.00, '出行', 'cover-h', '/piture/8.jpg', 1)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    price = VALUES(price),
    tag = VALUES(tag),
    cover_class = VALUES(cover_class),
    cover_image = VALUES(cover_image),
    status = VALUES(status);

INSERT INTO mall_product_profile (product_id, category_path, sales_count, rating_percent, self_operated, logistics_badge, promo_line, footer_promo) VALUES
    (1, '数码 / 影音 / 耳机', 12000, 99, 1, 1, '6期免息 · 99%好评', '满299减40'),
    (2, '电脑 / 办公 / 外设', 5600, 98, 1, 1, '白条12期免息', '买2件减30'),
    (3, '厨具 / 水具 / 保温杯', 32000, 99, 0, 1, '自营配送', ''),
    (4, '服饰 / 男装 / T恤', 89000, 97, 0, 1, '', '2件8折'),
    (5, '数码 / 智能设备 / 手环', 21000, 98, 1, 0, '好评2万+', ''),
    (6, '食品 / 休闲零食 / 坚果', 4500, 99, 0, 1, '', '满99减10'),
    (7, '家居 / 灯具 / 台灯', 7800, 99, 1, 1, '30天价保', ''),
    (8, '箱包 / 拉杆箱 / 登机箱', 6600, 98, 0, 1, '分期免息', '')
ON DUPLICATE KEY UPDATE
    category_path = VALUES(category_path),
    sales_count = VALUES(sales_count),
    rating_percent = VALUES(rating_percent),
    self_operated = VALUES(self_operated),
    logistics_badge = VALUES(logistics_badge),
    promo_line = VALUES(promo_line),
    footer_promo = VALUES(footer_promo);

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
ON DUPLICATE KEY UPDATE
    available_quantity = VALUES(available_quantity);

-- -----------------------------------------------------------------------------
-- 首页：侧栏分类 / 轮播 / 右侧促销位
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mall_home_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    label       VARCHAR(128) NOT NULL COMMENT '展示文案，如 电脑 / 办公 / 文具',
    icon_class  VARCHAR(64)  NOT NULL DEFAULT 'nav-ico-default',
    sort_order  INT          NOT NULL DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_home_cat_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS mall_home_banner (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    headline    VARCHAR(200) NOT NULL,
    subline     VARCHAR(300) NOT NULL DEFAULT '',
    badge       VARCHAR(64)  NOT NULL DEFAULT 'HOT',
    bg_class    VARCHAR(64)  NOT NULL DEFAULT 'jd-slide-pink',
    sort_order  INT          NOT NULL DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_home_banner_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS mall_home_promo (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    title            VARCHAR(128) NOT NULL,
    description_line VARCHAR(256) NOT NULL DEFAULT '',
    image_url        VARCHAR(512) NOT NULL DEFAULT '',
    sort_order       INT          NOT NULL DEFAULT 0,
    status           TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_home_promo_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO mall_home_category (id, label, icon_class, sort_order, status) VALUES
    (1, '电脑 / 办公 / 文具', 'nav-ico-pc', 1, 1),
    (2, '手机 / 运营商 / 数码', 'nav-ico-phone', 2, 1),
    (3, '家居 / 家装 / 厨具', 'nav-ico-home', 3, 1),
    (4, '服饰 / 内衣 / 运动', 'nav-ico-fashion', 4, 1),
    (5, '美妆 / 个护 / 宠物', 'nav-ico-beauty', 5, 1),
    (6, '食品 / 酒类 / 生鲜', 'nav-ico-food', 6, 1),
    (7, '母婴 / 玩具 / 乐器', 'nav-ico-baby', 7, 1),
    (8, '汽车 / 医药 / 图书', 'nav-ico-more', 8, 1)
ON DUPLICATE KEY UPDATE label = VALUES(label), icon_class = VALUES(icon_class), sort_order = VALUES(sort_order), status = VALUES(status);

INSERT INTO mall_home_banner (id, headline, subline, badge, bg_class, sort_order, status) VALUES
    (1, '数码焕新季', '爆款直降 · 白条免息', 'HOT', 'jd-slide-pink', 1, 1),
    (2, '品质家居馆', '满300减50 上不封顶', 'NEW', 'jd-slide-blue', 2, 1),
    (3, '运动户外精选', '限时秒杀 低至5折', 'GO', 'jd-slide-orange', 3, 1)
ON DUPLICATE KEY UPDATE headline = VALUES(headline), subline = VALUES(subline), badge = VALUES(badge), bg_class = VALUES(bg_class), sort_order = VALUES(sort_order), status = VALUES(status);

INSERT INTO mall_home_promo (id, title, description_line, image_url, sort_order, status) VALUES
    (1, '国家补贴', '家电数码至高立减', '/piture/1.jpg', 1, 1),
    (2, '美妆礼遇', '大牌小样限时领', '/piture/3.jpg', 2, 1),
    (3, '超市好物', '纸品清洁满99减30', '/piture/6.jpg', 3, 1),
    (4, '工具五金', '专业工具一站购', '/piture/7.jpg', 4, 1)
ON DUPLICATE KEY UPDATE title = VALUES(title), description_line = VALUES(description_line), image_url = VALUES(image_url), sort_order = VALUES(sort_order), status = VALUES(status);

-- =============================================================================
-- 收货地址服务独立库 mall_address（与 mall / mall_payment 分离）
-- =============================================================================

CREATE DATABASE IF NOT EXISTS mall_address DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mall_address;

CREATE TABLE IF NOT EXISTS user_address (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL COMMENT 'mall-auth 用户 id',
    receiver_name   VARCHAR(64)  NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    province        VARCHAR(32)  NOT NULL,
    city            VARCHAR(32)  NOT NULL,
    district        VARCHAR(32)  NOT NULL,
    detail_line     VARCHAR(255) NOT NULL,
    is_default      TINYINT      NOT NULL DEFAULT 0 COMMENT '1 默认',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_address_user (user_id),
    KEY idx_user_address_default (user_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

package com.onlinemall.common.domain;

import lombok.Data;

import java.io.Serializable;
import java.time.Instant;

/**
 * 领域实体公共基类，封装主键与审计时间字段。
 * <p>各业务实体可继承本类，便于 MyBatis 映射与表结构统一。
 */
@Data
public abstract class BaseEntity implements Serializable {

    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
}

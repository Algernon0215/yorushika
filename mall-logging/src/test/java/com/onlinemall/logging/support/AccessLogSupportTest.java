package com.onlinemall.logging.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** AccessLogSupport 单元测试：校验访问日志路径排除规则。 */
class AccessLogSupportTest {

    @Test
    /**
     * 业务方法：excludesPrefixAndExact。
     */
    void excludesPrefixAndExact() {
        List<String> p = List.of("/actuator/**", "/health");
        assertThat(AccessLogSupport.isExcluded("/actuator/health", p)).isTrue();
        assertThat(AccessLogSupport.isExcluded("/api/foo", p)).isFalse();
        assertThat(AccessLogSupport.isExcluded("/health", p)).isTrue();
    }
}

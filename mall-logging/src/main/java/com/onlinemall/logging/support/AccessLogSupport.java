package com.onlinemall.logging.support;

import java.util.List;

/** 简单路径排除（支持后缀 {@code /**} 与精确匹配）。 */
public final class AccessLogSupport {

    /**
     * 业务方法：AccessLogSupport。
     */
    private AccessLogSupport() {}

    /**
     * 判断请求路径是否命中排除规则（不打访问日志等）。
     */
    public static boolean isExcluded(String path, List<String> excludePatterns) {
        if (path == null || excludePatterns == null) {
            return false;
        }
        for (String raw : excludePatterns) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String p = raw.trim();
            if (p.endsWith("/**")) {
                String prefix = p.substring(0, p.length() - 2);
                if (path.startsWith(prefix)) {
                    return true;
                }
            } else if (path.equals(p)) {
                return true;
            }
        }
        return false;
    }
}

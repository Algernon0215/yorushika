package com.onlinemall.logging.mdc;

/** {@link org.slf4j.MDC} 键名，供 logback pattern 使用，例如 {@code %X{traceId}}。 */
public final class MdcKeys {

    public static final String TRACE_ID = "traceId";

    /**
     * 业务方法：MdcKeys。
     */
    private MdcKeys() {}
}

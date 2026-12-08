package com.nova.anonymousplanet.logging.trace;

/**
 * 서비스 간 traceId 전파에 사용하는 상수.
 */
public final class TraceIdConstants {

    /** 서비스 간 전파되는 HTTP 헤더 이름 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /** MDC 키 (로그 패턴에서 %X{traceId}로 사용) */
    public static final String TRACE_ID_MDC_KEY = "traceId";

    private TraceIdConstants() {
    }
}

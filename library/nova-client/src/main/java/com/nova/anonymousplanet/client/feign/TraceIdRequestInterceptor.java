package com.nova.anonymousplanet.client.feign;

import com.nova.anonymousplanet.logging.trace.TraceIdConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;

/**
 * 현재 요청의 traceId를 다음 서비스 호출 헤더로 전파한다.
 */
public class TraceIdRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        String traceId = MDC.get(TraceIdConstants.TRACE_ID_MDC_KEY);
        if (traceId != null) {
            template.header(TraceIdConstants.TRACE_ID_HEADER, traceId);
        }
    }
}

package com.nova.anonymousplanet.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * 진입점에서 X-Trace-Id를 부여해 하위 서비스로 전달하고, 요청/응답을 로그로 남긴다.
 * (하위 서비스에서는 nova-logging의 TraceIdFilter가 이 값을 MDC에 넣는다)
 */
@Slf4j
@Component
public class TraceIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String incoming = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
        String traceId = StringUtils.hasText(incoming)
                ? incoming
                : UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(TRACE_ID_HEADER, traceId)
                .build();
        // 하위 서비스도 같은 헤더를 돌려주므로, 응답 직전에 set으로 덮어써 한 번만 나가게 한다
        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(TRACE_ID_HEADER, traceId);
            return Mono.empty();
        });

        long start = System.currentTimeMillis();
        log.info("[{}] --> {} {}", traceId, request.getMethod(), request.getURI().getPath());
        return chain.filter(exchange.mutate().request(request).build())
                .doFinally(signal -> log.info("[{}] <-- {} ({}ms)", traceId,
                        exchange.getResponse().getStatusCode(), System.currentTimeMillis() - start));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

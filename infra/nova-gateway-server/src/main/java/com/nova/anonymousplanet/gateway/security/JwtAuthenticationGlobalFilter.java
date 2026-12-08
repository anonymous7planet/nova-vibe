package com.nova.anonymousplanet.gateway.security;

import com.nova.anonymousplanet.core.auth.AuthHeaders;
import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.core.exception.ErrorCode;
import com.nova.anonymousplanet.core.response.ApiResponse;
import com.nova.anonymousplanet.jwt.JwtTokenProvider;
import com.nova.anonymousplanet.jwt.TokenClaims;
import com.nova.anonymousplanet.jwt.TokenErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * JWT 인증 필터.
 * <ol>
 *   <li>클라이언트가 보낸 X-Member-* 헤더는 무조건 제거 (위조 방지)</li>
 *   <li>public 경로(가입/로그인/재발급)는 토큰 없이 통과</li>
 *   <li>그 외는 Authorization: Bearer 토큰을 검증하고 X-Member-Uuid / X-Member-Role 을 붙여 전달</li>
 *   <li>실패 시 ApiResponse 형식으로 401 응답 (T001 없음 / T002 만료 / T003 위조)</li>
 * </ol>
 */
@Slf4j
@Component
@EnableConfigurationProperties(GatewaySecurityProperties.class)
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final JsonMapper jsonMapper;
    private final List<PathPattern> publicPaths;

    public JwtAuthenticationGlobalFilter(JwtTokenProvider jwtTokenProvider, JsonMapper jsonMapper,
                                         GatewaySecurityProperties properties) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.jsonMapper = jsonMapper;
        this.publicPaths = properties.publicPaths().stream()
                .map(PathPatternParser.defaultInstance::parse)
                .toList();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest stripped = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(AuthHeaders.MEMBER_UUID);
                    headers.remove(AuthHeaders.MEMBER_ROLE);
                })
                .build();

        if (isPublic(stripped)) {
            return chain.filter(exchange.mutate().request(stripped).build());
        }

        String authorization = stripped.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return unauthorized(exchange.getResponse(), TokenErrorCode.TOKEN_MISSING);
        }

        TokenClaims claims;
        try {
            claims = jwtTokenProvider.parse(authorization.substring(BEARER_PREFIX.length()));
        } catch (BaseException e) {
            return unauthorized(exchange.getResponse(), e.getErrorCode());
        }

        ServerHttpRequest authenticated = stripped.mutate()
                .header(AuthHeaders.MEMBER_UUID, claims.memberUuid().toString())
                .header(AuthHeaders.MEMBER_ROLE, claims.role())
                .build();
        return chain.filter(exchange.mutate().request(authenticated).build());
    }

    private boolean isPublic(ServerHttpRequest request) {
        PathContainer path = request.getPath().pathWithinApplication();
        return publicPaths.stream().anyMatch(pattern -> pattern.matches(path));
    }

    private Mono<Void> unauthorized(ServerHttpResponse response, ErrorCode errorCode) {
        log.debug("[Gateway] 인증 실패 - {}", errorCode.getCode());
        response.setStatusCode(HttpStatus.valueOf(errorCode.getStatus()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = jsonMapper.writeValueAsBytes(ApiResponse.fail(errorCode));
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1; // TraceIdGlobalFilter 다음
    }
}

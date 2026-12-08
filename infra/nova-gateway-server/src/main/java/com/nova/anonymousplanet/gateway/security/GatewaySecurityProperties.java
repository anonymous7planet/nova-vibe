package com.nova.anonymousplanet.gateway.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 토큰 없이 통과시킬 경로 (nova.gateway.public-paths, PathPattern 문법).
 */
@ConfigurationProperties(prefix = "nova.gateway")
public record GatewaySecurityProperties(List<String> publicPaths) {

    public GatewaySecurityProperties {
        if (publicPaths == null) {
            publicPaths = List.of("/api/auth/signup", "/api/auth/login", "/api/auth/refresh");
        }
    }
}

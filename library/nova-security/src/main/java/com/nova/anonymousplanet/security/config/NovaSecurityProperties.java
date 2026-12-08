package com.nova.anonymousplanet.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 서비스별 인증 없이 허용할 경로 (nova.security.permit-all-paths).
 * 기본 허용 경로(actuator health, h2-console, /internal/**)에 추가된다.
 */
@ConfigurationProperties(prefix = "nova.security")
public record NovaSecurityProperties(List<String> permitAllPaths) {

    public NovaSecurityProperties {
        if (permitAllPaths == null) permitAllPaths = List.of();
    }
}

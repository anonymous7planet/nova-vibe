package com.nova.anonymousplanet.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 설정 (config-repo/application.yml 의 nova.jwt.*).
 *
 * @param secret               HS256 서명 키 (Base64, 디코딩 후 32바이트 이상)
 * @param issuer               토큰 발급자
 * @param accessTokenValidity  Access Token 유효기간
 * @param refreshTokenValidity Refresh Token 유효기간
 */
@ConfigurationProperties(prefix = "nova.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        Duration accessTokenValidity,
        Duration refreshTokenValidity
) {

    public JwtProperties {
        if (issuer == null) issuer = "nova-auth-service";
        if (accessTokenValidity == null) accessTokenValidity = Duration.ofMinutes(30);
        if (refreshTokenValidity == null) refreshTokenValidity = Duration.ofDays(14);
    }
}

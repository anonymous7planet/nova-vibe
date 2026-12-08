package com.nova.anonymousplanet.jwt;

import com.nova.anonymousplanet.core.exception.BaseException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

/**
 * Access Token(JWT, HS256) 발급/검증.
 * Refresh Token은 JWT가 아닌 랜덤 문자열로 auth-service DB에서 관리한다.
 */
public class JwtTokenProvider {

    private static final String ROLE_CLAIM = "role";

    private final JwtProperties properties;
    private final SecretKey key;
    private final JwtParser parser;

    public JwtTokenProvider(JwtProperties properties) {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new IllegalStateException("nova.jwt.secret 이 설정되지 않았습니다.");
        }
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .build();
    }

    public String createAccessToken(UUID memberUuid, String role) {
        Date now = new Date();
        return Jwts.builder()
                .issuer(properties.issuer())
                .subject(memberUuid.toString())
                .claim(ROLE_CLAIM, role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + properties.accessTokenValidity().toMillis()))
                .signWith(key)
                .compact();
    }

    /**
     * @throws BaseException TOKEN_EXPIRED / TOKEN_INVALID
     */
    public TokenClaims parse(String token) {
        try {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            return new TokenClaims(UUID.fromString(claims.getSubject()), claims.get(ROLE_CLAIM, String.class));
        } catch (ExpiredJwtException e) {
            throw new BaseException(TokenErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BaseException(TokenErrorCode.TOKEN_INVALID);
        }
    }

    public long getAccessTokenValiditySeconds() {
        return properties.accessTokenValidity().toSeconds();
    }

    public JwtProperties getProperties() {
        return properties;
    }
}

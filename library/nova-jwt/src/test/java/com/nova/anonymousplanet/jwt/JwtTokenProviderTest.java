package com.nova.anonymousplanet.jwt;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.core.id.UuidGenerators;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    static final String SECRET = "bm92YS1sb2NhbC1kZXYtand0LXNlY3JldC1rZXktMzJieXRlcyEhIQ==";

    @Test
    void createAndParse() {
        JwtTokenProvider provider = new JwtTokenProvider(new JwtProperties(SECRET, null, null, null));
        UUID memberUuid = UuidGenerators.v7();

        TokenClaims claims = provider.parse(provider.createAccessToken(memberUuid, "USER"));

        assertThat(claims.memberUuid()).isEqualTo(memberUuid);
        assertThat(claims.role()).isEqualTo("USER");
    }

    @Test
    void expiredToken() {
        JwtTokenProvider provider = new JwtTokenProvider(new JwtProperties(SECRET, null, Duration.ofSeconds(-1), null));
        String token = provider.createAccessToken(UuidGenerators.v7(), "USER");

        assertThatThrownBy(() -> provider.parse(token))
                .isInstanceOf(BaseException.class)
                .extracting(e -> ((BaseException) e).getErrorCode())
                .isEqualTo(TokenErrorCode.TOKEN_EXPIRED);
    }

    @Test
    void tamperedToken() {
        JwtTokenProvider provider = new JwtTokenProvider(new JwtProperties(SECRET, null, null, null));
        String token = provider.createAccessToken(UuidGenerators.v7(), "USER") + "x";

        assertThatThrownBy(() -> provider.parse(token))
                .extracting(e -> ((BaseException) e).getErrorCode())
                .isEqualTo(TokenErrorCode.TOKEN_INVALID);
    }
}

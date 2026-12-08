package com.nova.anonymousplanet.auth.interfaces.rest.auth.dto;

import java.util.UUID;

/**
 * @param expiresIn Access Token 남은 유효시간(초)
 */
public record TokenResponseDto(
        String tokenType,
        String accessToken,
        long expiresIn,
        String refreshToken,
        UUID memberUuid
) {

    public static TokenResponseDto bearer(String accessToken, long expiresIn, String refreshToken, UUID memberUuid) {
        return new TokenResponseDto("Bearer", accessToken, expiresIn, refreshToken, memberUuid);
    }
}

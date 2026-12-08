package com.nova.anonymousplanet.jwt;

import java.util.UUID;

/**
 * Access Token에서 꺼낸 인증 정보.
 *
 * @param memberUuid 회원 외부 ID (JWT sub)
 * @param role       회원 권한
 */
public record TokenClaims(UUID memberUuid, String role) {
}

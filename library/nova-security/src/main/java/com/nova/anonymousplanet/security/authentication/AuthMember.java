package com.nova.anonymousplanet.security.authentication;

import java.util.UUID;

/**
 * 인증된 회원. Controller에서 {@code @AuthenticationPrincipal AuthMember member}로 받는다.
 *
 * @param memberUuid 회원 외부 ID
 * @param role       권한 (USER, ADMIN ...)
 */
public record AuthMember(UUID memberUuid, String role) {
}

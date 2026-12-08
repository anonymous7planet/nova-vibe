package com.nova.anonymousplanet.auth.interfaces.rest.auth.dto;

import java.util.UUID;

/**
 * @param memberUuid 회원 외부 ID (내부 auto_increment ID는 노출하지 않는다)
 */
public record SignupResponseDto(UUID memberUuid, String email) {
}

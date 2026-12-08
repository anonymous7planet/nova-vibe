package com.nova.anonymousplanet.user.interfaces.internal.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * auth-service가 회원가입 시 호출하는 프로필 생성 요청.
 */
public record UserProfileCreateRequestDto(
        @NotNull UUID memberUuid,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 50) String name
) {
}

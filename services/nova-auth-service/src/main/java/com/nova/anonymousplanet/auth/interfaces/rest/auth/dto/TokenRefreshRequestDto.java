package com.nova.anonymousplanet.auth.interfaces.rest.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenRefreshRequestDto(@NotBlank String refreshToken) {
}

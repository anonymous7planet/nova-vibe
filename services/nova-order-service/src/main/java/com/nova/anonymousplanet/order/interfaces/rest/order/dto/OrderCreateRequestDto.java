package com.nova.anonymousplanet.order.interfaces.rest.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 주문자는 요청 본문이 아니라 인증 정보(X-Member-Uuid)에서 가져온다.
 */
public record OrderCreateRequestDto(
        @NotBlank @Size(max = 100) String productName,
        @Min(1) int quantity
) {
}

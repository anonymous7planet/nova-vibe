package com.nova.anonymousplanet.order.infrastructure.client.user;

import java.util.UUID;

/**
 * user-service 응답 중 주문 서비스에 필요한 필드만 받는다.
 */
public record UserClientResponseDto(UUID memberUuid, String email, String name) {
}

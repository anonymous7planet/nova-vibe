package com.nova.anonymousplanet.order.interfaces.rest.order.dto;

import com.nova.anonymousplanet.order.domain.order.OrderEntity;
import com.nova.anonymousplanet.order.domain.order.OrderStatusCode;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponseDto(
        Long id,
        UUID memberUuid,
        String userName,
        String productName,
        int quantity,
        OrderStatusCode status,
        LocalDateTime createdAt
) {

    public static OrderResponseDto of(OrderEntity order, String userName) {
        return new OrderResponseDto(order.getId(), order.getMemberUuid(), userName, order.getProductName(),
                order.getQuantity(), order.getStatus(), order.getCreatedAt());
    }
}

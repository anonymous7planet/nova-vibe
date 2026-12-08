package com.nova.anonymousplanet.order.application.order;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.order.domain.order.OrderErrorCode;
import com.nova.anonymousplanet.order.domain.order.OrderRepository;
import com.nova.anonymousplanet.order.interfaces.rest.order.dto.OrderResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Order 조회(Query) 유스케이스. 본인 주문만 조회할 수 있다.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public OrderResponseDto getMyOrder(UUID memberUuid, Long orderId) {
        return orderRepository.findById(orderId)
                .filter(order -> order.isOrderedBy(memberUuid))   // 남의 주문은 존재 여부도 노출하지 않음
                .map(order -> OrderResponseDto.of(order, null))
                .orElseThrow(() -> new BaseException(OrderErrorCode.ORDER_NOT_FOUND));
    }

    public List<OrderResponseDto> getMyOrders(UUID memberUuid) {
        return orderRepository.findByMemberUuid(memberUuid).stream()
                .map(order -> OrderResponseDto.of(order, null))
                .toList();
    }
}

package com.nova.anonymousplanet.order.application.order;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.order.domain.order.OrderEntity;
import com.nova.anonymousplanet.order.domain.order.OrderErrorCode;
import com.nova.anonymousplanet.order.domain.order.OrderRepository;
import com.nova.anonymousplanet.order.domain.order.UserPort;
import com.nova.anonymousplanet.order.interfaces.rest.order.dto.OrderCreateRequestDto;
import com.nova.anonymousplanet.order.interfaces.rest.order.dto.OrderResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Order 생성(Command) 유스케이스. 주문자 프로필을 user-service에서 확인한다.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class OrderCommandService {

    private final OrderRepository orderRepository;
    private final UserPort userPort;

    public OrderResponseDto create(UUID memberUuid, OrderCreateRequestDto request) {
        UserPort.OrderUserInfo user = userPort.findUser(memberUuid)
                .orElseThrow(() -> new BaseException(OrderErrorCode.ORDER_USER_NOT_FOUND));

        OrderEntity saved = orderRepository.save(OrderEntity.builder()
                .memberUuid(user.memberUuid())
                .productName(request.productName())
                .quantity(request.quantity())
                .build());
        return OrderResponseDto.of(saved, user.name());
    }
}

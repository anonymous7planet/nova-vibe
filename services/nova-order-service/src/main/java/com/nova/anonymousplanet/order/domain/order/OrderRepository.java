package com.nova.anonymousplanet.order.domain.order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Order 영속성 포트. 구현은 infrastructure 계층에 둔다.
 */
public interface OrderRepository {

    OrderEntity save(OrderEntity order);

    Optional<OrderEntity> findById(Long id);

    List<OrderEntity> findByMemberUuid(UUID memberUuid);
}

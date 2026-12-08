package com.nova.anonymousplanet.order.infrastructure.order;

import com.nova.anonymousplanet.order.domain.order.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByMemberUuid(UUID memberUuid);
}

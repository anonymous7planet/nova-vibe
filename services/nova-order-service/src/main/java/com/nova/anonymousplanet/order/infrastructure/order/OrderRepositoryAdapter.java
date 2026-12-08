package com.nova.anonymousplanet.order.infrastructure.order;

import com.nova.anonymousplanet.order.domain.order.OrderEntity;
import com.nova.anonymousplanet.order.domain.order.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    @Override
    public OrderEntity save(OrderEntity order) {
        return orderJpaRepository.save(order);
    }

    @Override
    public Optional<OrderEntity> findById(Long id) {
        return orderJpaRepository.findById(id);
    }

    @Override
    public List<OrderEntity> findByMemberUuid(UUID memberUuid) {
        return orderJpaRepository.findByMemberUuid(memberUuid);
    }
}

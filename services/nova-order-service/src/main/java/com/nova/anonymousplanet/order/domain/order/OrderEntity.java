package com.nova.anonymousplanet.order.domain.order;

import com.nova.anonymousplanet.persistence.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Entity
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 주문자. 다른 서비스의 회원은 FK 없이 외부 ID(UUID)로만 참조한다 */
    @Column(nullable = false)
    private UUID memberUuid;

    @Column(nullable = false, length = 100)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 3)
    private OrderStatusCode status;

    @Builder
    private OrderEntity(UUID memberUuid, String productName, int quantity) {
        this.memberUuid = memberUuid;
        this.productName = productName;
        this.quantity = quantity;
        this.status = OrderStatusCode.CREATED;
    }

    public boolean isOrderedBy(UUID memberUuid) {
        return this.memberUuid.equals(memberUuid);
    }
}

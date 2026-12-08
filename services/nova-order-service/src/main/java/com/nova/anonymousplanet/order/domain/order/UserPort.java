package com.nova.anonymousplanet.order.domain.order;

import java.util.Optional;
import java.util.UUID;

/**
 * 주문 도메인이 필요로 하는 사용자 정보 조회 포트. 구현은 Feign 어댑터.
 */
public interface UserPort {

    Optional<OrderUserInfo> findUser(UUID memberUuid);

    record OrderUserInfo(UUID memberUuid, String name) {
    }
}

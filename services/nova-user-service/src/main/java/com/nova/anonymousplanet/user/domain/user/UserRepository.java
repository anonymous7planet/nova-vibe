package com.nova.anonymousplanet.user.domain.user;

import java.util.Optional;
import java.util.UUID;

/**
 * User 영속성 포트. 구현은 infrastructure 계층에 둔다.
 */
public interface UserRepository {

    UserEntity save(UserEntity user);

    Optional<UserEntity> findByMemberUuid(UUID memberUuid);

    boolean existsByMemberUuid(UUID memberUuid);
}

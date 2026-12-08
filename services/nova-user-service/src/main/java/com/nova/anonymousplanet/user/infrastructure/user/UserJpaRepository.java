package com.nova.anonymousplanet.user.infrastructure.user;

import com.nova.anonymousplanet.user.domain.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByMemberUuid(UUID memberUuid);

    boolean existsByMemberUuid(UUID memberUuid);
}

package com.nova.anonymousplanet.auth.infrastructure.member;

import com.nova.anonymousplanet.auth.domain.member.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface MemberJpaRepository extends JpaRepository<MemberEntity, Long> {

    Optional<MemberEntity> findByEmail(String email);

    Optional<MemberEntity> findByUuid(UUID uuid);

    boolean existsByEmail(String email);
}

package com.nova.anonymousplanet.auth.domain.member;

import java.util.Optional;
import java.util.UUID;

public interface MemberRepository {

    MemberEntity save(MemberEntity member);

    Optional<MemberEntity> findById(Long id);

    Optional<MemberEntity> findByEmail(String email);

    Optional<MemberEntity> findByUuid(UUID uuid);

    boolean existsByEmail(String email);
}

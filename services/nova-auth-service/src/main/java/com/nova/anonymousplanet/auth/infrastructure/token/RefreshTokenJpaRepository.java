package com.nova.anonymousplanet.auth.infrastructure.token;

import com.nova.anonymousplanet.auth.domain.token.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("delete from RefreshTokenEntity t where t.memberId = :memberId")
    void deleteAllByMemberId(@Param("memberId") Long memberId);
}

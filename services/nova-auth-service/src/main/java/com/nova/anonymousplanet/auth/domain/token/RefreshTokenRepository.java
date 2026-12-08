package com.nova.anonymousplanet.auth.domain.token;

import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshTokenEntity save(RefreshTokenEntity refreshToken);

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    void delete(RefreshTokenEntity refreshToken);

    void deleteAllByMemberId(Long memberId);
}

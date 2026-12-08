package com.nova.anonymousplanet.auth.infrastructure.token;

import com.nova.anonymousplanet.auth.domain.token.RefreshTokenEntity;
import com.nova.anonymousplanet.auth.domain.token.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository refreshTokenJpaRepository;

    @Override
    public RefreshTokenEntity save(RefreshTokenEntity refreshToken) {
        return refreshTokenJpaRepository.save(refreshToken);
    }

    @Override
    public Optional<RefreshTokenEntity> findByTokenHash(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHash(tokenHash);
    }

    @Override
    public void delete(RefreshTokenEntity refreshToken) {
        refreshTokenJpaRepository.delete(refreshToken);
    }

    @Override
    public void deleteAllByMemberId(Long memberId) {
        refreshTokenJpaRepository.deleteAllByMemberId(memberId);
    }
}

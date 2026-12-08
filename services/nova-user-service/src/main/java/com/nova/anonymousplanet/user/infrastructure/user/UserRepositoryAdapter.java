package com.nova.anonymousplanet.user.infrastructure.user;

import com.nova.anonymousplanet.user.domain.user.UserEntity;
import com.nova.anonymousplanet.user.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository userJpaRepository;

    @Override
    public UserEntity save(UserEntity user) {
        return userJpaRepository.save(user);
    }

    @Override
    public Optional<UserEntity> findByMemberUuid(UUID memberUuid) {
        return userJpaRepository.findByMemberUuid(memberUuid);
    }

    @Override
    public boolean existsByMemberUuid(UUID memberUuid) {
        return userJpaRepository.existsByMemberUuid(memberUuid);
    }
}

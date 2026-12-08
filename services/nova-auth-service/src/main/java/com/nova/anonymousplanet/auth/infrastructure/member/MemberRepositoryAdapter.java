package com.nova.anonymousplanet.auth.infrastructure.member;

import com.nova.anonymousplanet.auth.domain.member.MemberEntity;
import com.nova.anonymousplanet.auth.domain.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MemberRepositoryAdapter implements MemberRepository {

    private final MemberJpaRepository memberJpaRepository;

    @Override
    public MemberEntity save(MemberEntity member) {
        return memberJpaRepository.save(member);
    }

    @Override
    public Optional<MemberEntity> findById(Long id) {
        return memberJpaRepository.findById(id);
    }

    @Override
    public Optional<MemberEntity> findByEmail(String email) {
        return memberJpaRepository.findByEmail(email);
    }

    @Override
    public Optional<MemberEntity> findByUuid(UUID uuid) {
        return memberJpaRepository.findByUuid(uuid);
    }

    @Override
    public boolean existsByEmail(String email) {
        return memberJpaRepository.existsByEmail(email);
    }
}

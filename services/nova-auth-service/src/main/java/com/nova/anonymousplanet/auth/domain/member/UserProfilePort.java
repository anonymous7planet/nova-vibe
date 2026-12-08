package com.nova.anonymousplanet.auth.domain.member;

import java.util.UUID;

/**
 * 회원가입 시 user-service에 프로필을 만드는 포트. 구현은 Feign 어댑터.
 */
public interface UserProfilePort {

    void createProfile(UUID memberUuid, String email, String name);
}

package com.nova.anonymousplanet.user.application.user;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.user.domain.user.UserEntity;
import com.nova.anonymousplanet.user.domain.user.UserErrorCode;
import com.nova.anonymousplanet.user.domain.user.UserRepository;
import com.nova.anonymousplanet.user.interfaces.internal.user.dto.UserProfileCreateRequestDto;
import com.nova.anonymousplanet.user.interfaces.rest.user.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User 프로필 생성/수정(Command) 유스케이스.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserCommandService {

    private final UserRepository userRepository;

    public UserResponseDto createProfile(UserProfileCreateRequestDto request) {
        if (userRepository.existsByMemberUuid(request.memberUuid())) {
            throw new BaseException(UserErrorCode.DUPLICATE_PROFILE);
        }
        UserEntity saved = userRepository.save(UserEntity.builder()
                .memberUuid(request.memberUuid())
                .email(request.email())
                .name(request.name())
                .build());
        return UserResponseDto.from(saved);
    }
}

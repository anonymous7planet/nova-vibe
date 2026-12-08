package com.nova.anonymousplanet.user.interfaces.rest.user.dto;

import com.nova.anonymousplanet.user.domain.user.UserEntity;
import com.nova.anonymousplanet.user.domain.user.UserStatusCode;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 내부 ID(auto_increment)는 응답에 넣지 않는다.
 */
public record UserResponseDto(
        UUID memberUuid,
        String email,
        String name,
        UserStatusCode status,
        LocalDateTime createdAt
) {

    public static UserResponseDto from(UserEntity user) {
        return new UserResponseDto(user.getMemberUuid(), user.getEmail(), user.getName(), user.getStatus(),
                user.getCreatedAt());
    }
}

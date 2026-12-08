package com.nova.anonymousplanet.user.application.user;

import com.nova.anonymousplanet.user.domain.user.UserNotFoundException;
import com.nova.anonymousplanet.user.domain.user.UserRepository;
import com.nova.anonymousplanet.user.interfaces.rest.user.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * User 조회(Query) 유스케이스.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserQueryService {

    private final UserRepository userRepository;

    public UserResponseDto getUser(UUID memberUuid) {
        return userRepository.findByMemberUuid(memberUuid)
                .map(UserResponseDto::from)
                .orElseThrow(() -> new UserNotFoundException(memberUuid));
    }
}

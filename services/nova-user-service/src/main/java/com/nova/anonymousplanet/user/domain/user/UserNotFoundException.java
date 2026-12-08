package com.nova.anonymousplanet.user.domain.user;

import com.nova.anonymousplanet.core.exception.BaseException;

import java.util.UUID;

public class UserNotFoundException extends BaseException {

    public UserNotFoundException(UUID memberUuid) {
        super(UserErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다. memberUuid=" + memberUuid);
    }
}

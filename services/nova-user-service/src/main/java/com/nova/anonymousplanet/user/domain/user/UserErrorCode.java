package com.nova.anonymousplanet.user.domain.user;

import com.nova.anonymousplanet.core.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {

    USER_NOT_FOUND(404, "U001", "사용자를 찾을 수 없습니다."),
    DUPLICATE_PROFILE(409, "U002", "이미 프로필이 존재하는 회원입니다.");

    private final int status;
    private final String code;
    private final String message;
}

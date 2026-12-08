package com.nova.anonymousplanet.auth.domain.member;

import com.nova.anonymousplanet.core.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {

    INVALID_CREDENTIALS(401, "A001", "이메일 또는 비밀번호가 올바르지 않습니다."),
    DUPLICATE_EMAIL(409, "A002", "이미 가입된 이메일입니다."),
    INVALID_REFRESH_TOKEN(401, "A003", "유효하지 않거나 만료된 Refresh Token입니다."),
    MEMBER_NOT_ACTIVE(403, "A004", "사용할 수 없는 계정입니다.");

    private final int status;
    private final String code;
    private final String message;
}

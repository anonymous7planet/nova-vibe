package com.nova.anonymousplanet.jwt;

import com.nova.anonymousplanet.core.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TokenErrorCode implements ErrorCode {

    TOKEN_MISSING(401, "T001", "인증 토큰이 필요합니다."),
    TOKEN_EXPIRED(401, "T002", "인증 토큰이 만료되었습니다."),
    TOKEN_INVALID(401, "T003", "유효하지 않은 인증 토큰입니다.");

    private final int status;
    private final String code;
    private final String message;
}

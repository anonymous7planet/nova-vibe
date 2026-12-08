package com.nova.anonymousplanet.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 전 서비스 공통 에러 코드.
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT(400, "C001", "입력값이 올바르지 않습니다."),
    UNAUTHORIZED(401, "C002", "인증이 필요합니다."),
    FORBIDDEN(403, "C003", "접근 권한이 없습니다."),
    RESOURCE_NOT_FOUND(404, "C004", "요청한 리소스를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(405, "C005", "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_SERVER_ERROR(500, "C006", "서버 내부 오류가 발생했습니다."),
    EXTERNAL_SERVICE_ERROR(502, "C007", "외부 서비스 호출 중 오류가 발생했습니다.");

    private final int status;
    private final String code;
    private final String message;
}

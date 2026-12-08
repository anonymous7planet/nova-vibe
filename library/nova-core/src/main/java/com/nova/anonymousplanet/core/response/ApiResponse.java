package com.nova.anonymousplanet.core.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nova.anonymousplanet.core.exception.ErrorCode;

import java.time.LocalDateTime;

/**
 * 모든 REST API가 반환하는 공통 응답 포맷.
 *
 * @param success 성공 여부
 * @param code    결과 코드 (성공 시 "SUCCESS", 실패 시 ErrorCode#getCode)
 * @param message 결과 메시지
 * @param data    응답 데이터 (실패 시 null)
 * @param timestamp 응답 생성 시각
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        LocalDateTime timestamp
) {

    private static final String SUCCESS_CODE = "SUCCESS";

    /** 데이터를 담은 성공 응답을 생성한다. */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, SUCCESS_CODE, "요청이 성공했습니다.", data, LocalDateTime.now());
    }

    /** 데이터 없는 성공 응답을 생성한다. (data 필드는 JSON에서 생략됨) */
    public static ApiResponse<Void> ok() {
        return ok(null);
    }

    /** ErrorCode의 기본 메시지로 실패 응답을 생성한다. */
    public static <T> ApiResponse<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    /** ErrorCode에 상세 메시지를 덮어써서 실패 응답을 생성한다. */
    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, errorCode.getCode(), message, null, LocalDateTime.now());
    }
}

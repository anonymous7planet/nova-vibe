package com.nova.anonymousplanet.order.domain.order;

import com.nova.anonymousplanet.core.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderErrorCode implements ErrorCode {

    ORDER_NOT_FOUND(404, "O001", "주문을 찾을 수 없습니다."),
    ORDER_USER_NOT_FOUND(400, "O002", "주문자 정보를 찾을 수 없습니다.");

    private final int status;
    private final String code;
    private final String message;
}

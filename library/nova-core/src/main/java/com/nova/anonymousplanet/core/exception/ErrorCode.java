package com.nova.anonymousplanet.core.exception;

/**
 * 서비스별 에러 코드 enum이 구현하는 공통 인터페이스.
 * 웹 프레임워크에 의존하지 않도록 HTTP 상태는 int로 표현한다.
 */
public interface ErrorCode {

    int getStatus();

    String getCode();

    String getMessage();
}

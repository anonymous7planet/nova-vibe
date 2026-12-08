package com.nova.anonymousplanet.core.auth;

/**
 * Gateway가 JWT 검증 후 하위 서비스로 넘기는 인증 헤더.
 * Gateway는 클라이언트가 보낸 같은 이름의 헤더를 항상 제거한 뒤 다시 채운다.
 */
public final class AuthHeaders {

    /** 회원 외부 ID (UUID) */
    public static final String MEMBER_UUID = "X-Member-Uuid";

    /** 회원 권한 (예: USER, ADMIN) */
    public static final String MEMBER_ROLE = "X-Member-Role";

    private AuthHeaders() {
    }
}

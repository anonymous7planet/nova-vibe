# nova-security

서비스 공통 보안 설정 (Stateless REST API). 의존성만 추가하면 자동 설정된다.

- **인증**: Gateway가 JWT를 검증한 뒤 넣어준 `X-Member-Uuid` / `X-Member-Role` 헤더 → `AuthMember`
  - Controller: `@AuthenticationPrincipal AuthMember member`
- **기본 허용 경로**: `/actuator/health/**`, `/actuator/info`, `/h2-console/**`, `/internal/**`, `/error`
  - 서비스별 추가: `nova.security.permit-all-paths: [/api/auth/login, ...]`
- **나머지 경로**: 모두 인증 필요. 실패하면 `ApiResponse`로 응답(401 `C002` / 403 `C003`)
- **PasswordEncoder**: Delegating 방식(기본 bcrypt) 빈을 제공한다
- **재정의**: 서비스에서 `SecurityFilterChain` 빈을 정의하면 기본 설정 대신 그쪽이 사용된다

> ⚠️ 헤더를 믿는 구조이므로, 서비스 포트는 외부에 노출하지 말고 Gateway를 통해서만 접근하게 한다.
> `/internal/**`는 서비스끼리만 호출하는 경로이고, Gateway에는 라우팅하지 않는다.

# nova-jwt

Access Token(JWT, HS256) 발급·검증. auth-service(발급)와 gateway(검증)가 함께 쓴다.
웹 프레임워크에 의존하지 않아 WebFlux(Gateway)와 Servlet 양쪽에서 쓸 수 있다.

- `JwtTokenProvider`: `createAccessToken(memberUuid, role)` / `parse(token)` → `TokenClaims`
- `TokenErrorCode`: `T001` 토큰 없음, `T002` 만료, `T003` 유효하지 않음
- 설정: `nova.jwt.secret`(필수, Base64 32바이트 이상), `issuer`, `access-token-validity`, `refresh-token-validity`
- Refresh Token은 JWT가 아니라 랜덤 문자열이고, auth-service DB에 해시로 저장한다

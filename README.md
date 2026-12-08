# nova-base

Spring Boot MSA 프로젝트를 시작할 때 쓰는 기본 템플릿입니다.

| 구분 | 버전 |
|------|------|
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Cloud | 2026.0.0 |
| Gradle | 9.9.3 (Wrapper) |

## 모듈 구조

```
nova-base/
├─ infra/
│  ├─ nova-config-server      중앙 설정 (native, classpath:/config-repo)   :8888
│  ├─ nova-discovery-server   Eureka                                      :8761
│  └─ nova-gateway-server     Spring Cloud Gateway (WebFlux) + JWT 검증    :8000
├─ library/                   ※ bootJar 없는 java-library, 의존성만 추가하면 자동 설정
│  ├─ nova-core               ApiResponse, ErrorCode, BaseException, BaseCode, EnumUtils, UuidGenerators, AuthHeaders
│  ├─ nova-web                GlobalExceptionHandler (+ webmvc, validation)
│  ├─ nova-persistence        BaseEntity(Auditing), AbstractCodeConverter (+ data-jpa)
│  ├─ nova-logging            TraceIdFilter (X-Trace-Id → MDC)
│  ├─ nova-security           Gateway 헤더 인증(AuthMember), 401/403 ApiResponse, PasswordEncoder
│  ├─ nova-client             OpenFeign 공통 (traceId 전파, ErrorDecoder, LoadBalancer)
│  └─ nova-jwt                Access Token 발급/검증 (auth-service, gateway 공용)
├─ services/
│  ├─ nova-auth-service       회원 계정 · 회원가입 · 로그인 · 토큰 재발급 · 로그아웃  :8083
│  ├─ nova-user-service       회원 프로필 (JPA + H2)                      :8081
│  └─ nova-order-service      주문 (JPA + H2, Feign으로 user-service 호출) :8082
├─ docker/
│  ├─ compose/docker-compose.local.yml
│  └─ env/.env.local
├─ build.gradle               공통 빌드 설정 (BOM, Lombok, 모듈 유형별 플러그인)
├─ common-dependencies.gradle infra / services 공통 의존성
└─ nova-naming-convention.md  네이밍·패키지 컨벤션
```

설정 위치:

- 각 서비스의 `application.yml`: 포트, 이름, config server 주소만 있음
- 그 외 설정(DB, JWT, Eureka, 로깅, Gateway 라우트): `infra/nova-config-server/src/main/resources/config-repo/`

## 회원 ID 정책

| 구분 | 컬럼 | 용도 |
|------|------|------|
| 내부 ID | `id BIGINT AUTO_INCREMENT` | PK와 같은 서비스 안의 JOIN에만 사용. API 응답에는 절대 넣지 않음 |
| 외부 ID | `uuid` / `member_uuid` (UUID v7) | API 응답, JWT `sub`, 서비스 간 참조 |

- 외부 ID는 auth-service가 가입할 때 `UuidGenerators.v7()`로 발급합니다.
- user-service와 order-service는 같은 값을 `memberUuid`로 저장합니다.
- v7을 쓰는 이유: 시간순으로 정렬되는 UUID라, 무작위인 v4보다 인덱스 insert 성능이 좋습니다.

## 인증 구조

```
Client ──(Authorization: Bearer AT)──▶ Gateway ──(X-Member-Uuid, X-Member-Role)──▶ 각 서비스
                                        │ JWT 검증 (nova-jwt)                   │ nova-security가 헤더 → AuthMember
                                        │ 클라이언트가 보낸 X-Member-* 는 제거    │ @AuthenticationPrincipal AuthMember
```

| API | 설명 | 토큰 |
|-----|------|------|
| `POST /api/auth/signup` | 가입. 계정을 만들고 Feign으로 user-service 프로필도 생성 | X |
| `POST /api/auth/login` | Access Token(JWT 30분)과 Refresh Token(14일) 발급 | X |
| `POST /api/auth/refresh` | 재발급. 사용한 Refresh Token은 폐기됨(rotation) | X |
| `POST /api/auth/logout` | 해당 회원의 Refresh Token 전부 폐기 | O |
| `GET /api/users/me` | 내 프로필 | O |
| `POST /api/orders`, `GET /api/orders`, `GET /api/orders/{id}` | 내 주문 생성 / 목록 / 상세 | O |

- **Refresh Token**: JWT가 아니라 256bit 랜덤 문자열입니다. DB에는 SHA-256 해시만 저장합니다.
- **`/internal/**`**: 서비스끼리만 쓰는 API입니다. Gateway에 라우트가 없어서 외부에서는 접근할 수 없습니다.
- **에러 코드**:
  - 토큰: `T001` 없음 / `T002` 만료 / `T003` 유효하지 않음
  - 인증: `A001` 로그인 실패 / `A002` 이메일 중복 / `A003` Refresh Token 무효 / `A004` 비활성 계정
- ⚠️ 서비스는 Gateway가 넣어준 헤더를 믿습니다. 운영에서는 서비스 포트를 외부에 노출하지 말고, `JWT_SECRET`을 반드시 바꾸세요.

## 빌드 / 테스트

```bash
./gradlew build
```

## 로컬 실행

아래 순서대로 실행합니다. 서버마다 터미널을 하나씩 씁니다.

```bash
./gradlew :infra:nova-discovery-server:bootRun
./gradlew :infra:nova-config-server:bootRun
./gradlew :infra:nova-gateway-server:bootRun
./gradlew :services:nova-auth-service:bootRun
./gradlew :services:nova-user-service:bootRun
./gradlew :services:nova-order-service:bootRun
```

- Eureka 대시보드: http://localhost:8761
- H2 콘솔: http://localhost:8083/h2-console (JDBC URL `jdbc:h2:mem:nova_auth`)
  - user-service는 8081 / `nova_user`, order-service는 8082 / `nova_order`

## Docker 실행

```bash
./gradlew bootJar
docker compose -f docker/compose/docker-compose.local.yml up -d --build
docker compose -f docker/compose/docker-compose.local.yml down
```

## 동작 확인 (Gateway 경유)

```bash
# 1) 가입
curl -X POST http://localhost:8000/api/auth/signup -H "Content-Type: application/json" \
     -d '{"email":"nova@example.com","password":"password123!","name":"노바"}'

# 2) 로그인 → data.accessToken / data.refreshToken
curl -X POST http://localhost:8000/api/auth/login -H "Content-Type: application/json" \
     -d '{"email":"nova@example.com","password":"password123!"}'

# 3) 토큰으로 호출
curl http://localhost:8000/api/users/me -H "Authorization: Bearer {accessToken}"
curl -X POST http://localhost:8000/api/orders -H "Authorization: Bearer {accessToken}" \
     -H "Content-Type: application/json" -d '{"productName":"우주선","quantity":2}'

# 4) 재발급 / 로그아웃
curl -X POST http://localhost:8000/api/auth/refresh -H "Content-Type: application/json" -d '{"refreshToken":"{refreshToken}"}'
curl -X POST http://localhost:8000/api/auth/logout -H "Authorization: Bearer {accessToken}"
```

응답은 모두 같은 형식입니다.

```json
{ "success": true, "code": "SUCCESS", "message": "요청이 성공했습니다.", "data": { ... }, "timestamp": "..." }
{ "success": false, "code": "T001", "message": "인증 토큰이 필요합니다.", "timestamp": "..." }
```

## 새 서비스 추가하기

1. `services/nova-xxx-service` 폴더를 만듭니다. `nova-order-service`를 복사한 뒤 패키지와 클래스 이름을 바꾸면 됩니다.
2. `settings.gradle`에 `include` 블록을 추가합니다.
3. `build.gradle`에서 필요한 library를 `implementation project(':library:nova-xxx')`로 추가합니다.
4. config-repo에 `nova-xxx-service.yml`을 추가합니다.
   - 인증 없이 열 경로가 있으면 `nova.security.permit-all-paths`에 적습니다.
5. Gateway 라우트(`config-repo/nova-gateway-server.yml`)에 경로를 추가합니다.
   - 토큰 없이 열 경로는 `nova.gateway.public-paths`에도 추가합니다.
6. `docker-compose.local.yml`에 서비스를 추가합니다.

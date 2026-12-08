# 🌌 Nova 프로젝트 네이밍 컨벤션

Nova 프로젝트에서 사용하는 네이밍 컨벤션을 정리한 문서입니다. 각 이름은 명확성, 일관성, 유지보수 편의성을 기준으로 정했습니다.

---

## 🗂️ 모듈 네이밍

| 구분 | 위치 | 이름 규칙 | 예시 |
|------|------|-----------|------|
| 인프라 서버 | `infra/` | `nova-{역할}-server` | `nova-gateway-server` |
| 공통 라이브러리 | `library/` | `nova-{관심사}` | `nova-core`, `nova-web` |
| 비즈니스 서비스 | `services/` | `nova-{도메인}-service` | `nova-user-service` |

- 모듈 이름 = `spring.application.name` = Eureka 서비스 ID = config-repo 파일 이름(`{name}.yml`)
- 새 모듈은 `settings.gradle`에 `include` + `findProject(...)?.name` 형식으로 추가

---

## 📦 패키지 및 클래스 네이밍

| 유형 | 예시 | 설명 |
|------|------|------|
| 루트 패키지 | `com.nova.anonymousplanet.{도메인}` | 소문자, 서비스 도메인 기반 (`user`, `order`) |
| 하위 패키지 | `domain.user`, `application.user` | 도메인 중심 구조(Hexagonal Architecture)로 분리 |
| 엔티티 클래스 | `MemberEntity`, `UserEntity` | `Entity` 접미사, `BaseEntity` 상속 |
| DTO 클래스 | `UserCreateRequestDto`, `UserResponseDto` | `Dto` 접미사, 가능하면 `record` |
| 열거형 클래스 | `UserStatusCode` | `Code` 접미사, `BaseCode` 구현 |
| 에러 코드 | `UserErrorCode` | `ErrorCode` 구현, 코드값은 도메인 첫 글자 + 3자리 (`U001`) |
| 예외 클래스 | `UserNotFoundException` | `BaseException` 상속, 의미를 명확하게 |
| 유틸 클래스 | `EnumUtils` | 복수형 사용 |
| 서비스 클래스 | `UserCommandService`, `UserQueryService` | CUD → Command, 조회 → Query |
| 영속성 포트/어댑터 | `UserRepository` / `UserRepositoryAdapter` | 포트는 domain, 어댑터는 infrastructure |
| 외부 서비스 클라이언트 | `UserClient`, `UserClientAdapter` | Feign 인터페이스와 포트 구현체 |
| 내부 API Controller | `UserInternalController` | `/internal/**` 경로, `interfaces.internal` 패키지 |

---

## 🆔 식별자(ID) 컨벤션

| 구분 | 엔티티 필드 / 컬럼 | API 필드 | 규칙 |
|------|-------------------|----------|------|
| 내부 ID | `id` / `BIGINT AUTO_INCREMENT` | 노출 안 함 | PK, 같은 서비스 안의 참조(`RefreshTokenEntity.memberId`)에만 사용 |
| 회원 외부 ID (소유 서비스) | `MemberEntity.uuid` | `memberUuid` | auth-service가 `UuidGenerators.v7()`로 발급, 변경 불가(`updatable = false`) |
| 회원 외부 ID (참조 서비스) | `memberUuid` / `member_uuid` | `memberUuid` | 다른 서비스는 FK 없이 이 값만 저장 |

- 회원 관련 Request/Response DTO와 서비스 간 Feign DTO에는 내부 `id`를 절대 넣지 않습니다.
- 현재 로그인한 회원은 요청 본문이 아니라 `@AuthenticationPrincipal AuthMember`에서 가져옵니다.

---

## 🔁 Enum 관련 컨벤션

- 열거형 클래스는 접미사로 `Code`를 사용하고 `BaseCode`(`getCode`, `getDescription`)를 구현합니다.
- 각 Enum 안에 `AttributeConverter`를 `static class`로 정의합니다. 이 클래스는 `AbstractCodeConverter`를 상속합니다.

```java
@Converter(autoApply = true)
public static class UserStatusCodeConverter extends AbstractCodeConverter<UserStatusCode> {
    public UserStatusCodeConverter() { super(UserStatusCode.class); }
}
```

- 코드값 ↔ Enum 변환은 `EnumUtils.fromCode(...)`를 사용합니다.

---

## 🧱 Hexagonal Architecture 기반 구성

```
nova-user-service
└── src/main/java/com/nova/anonymousplanet/user
    ├── domain          # Entity, VO, Enum, ErrorCode, Repository/외부 포트 인터페이스
    │   └── user
    ├── application     # UseCase (XxxCommandService / XxxQueryService)
    │   └── user
    ├── interfaces      # Controller 및 외부 요청 처리, Request/Response DTO
    │   └── rest/user/dto
    └── infrastructure  # JPA 어댑터, Feign 클라이언트 등
        ├── user
        └── client
```

---

## ✨ 패키지 설명용 `package-info.java`

각 패키지에는 `package-info.java` 파일을 만들고, 이모지와 함께 짧은 설명을 씁니다.

```java
/**
 * 🧠 User 도메인 엔티티 및 코드 정의 패키지입니다.
 */
package com.nova.anonymousplanet.user.domain.user;
```

---

## 📡 API 컨벤션

| 구분 | 기준 |
|------|------|
| URL | `/api/{복수형 리소스}` (예: `/api/users/{id}`), Gateway에서 경로 그대로 라우팅 |
| 내부 API | 서비스 간 호출은 `/internal/{리소스}`. Gateway에 라우팅하지 않음 |
| 응답 | 모든 응답은 `ApiResponse<T>` (`ApiResponse.ok(data)` / 예외 → `GlobalExceptionHandler`) |
| 에러 코드 | 공통 `C`, 토큰 `T`, 인증 `A`, 도메인은 첫 글자(`U`, `O` …) + 3자리 |
| 인증 | `Authorization: Bearer {accessToken}` → Gateway가 `X-Member-Uuid`, `X-Member-Role`로 변환 |
| 추적 | `X-Trace-Id` 헤더로 Gateway → 서비스 → Feign 호출까지 전파 |

---

## 📌 기타 기준

| 구분 | 기준 |
|------|------|
| Builder 패턴 | 생성자 대신 명확한 빌더 제공. `@Builder`는 private 생성자에 사용 권장 |
| 엔티티 생성자 | `@NoArgsConstructor(access = AccessLevel.PROTECTED)` |
| VO vs DTO | VO는 도메인 모델 내부 표현용, DTO는 계층 간 전달용 |
| 서비스 간 참조 | 다른 서비스의 엔티티는 FK 없이 ID만 보관 (`OrderEntity.userId`) |

---

✅ **이 문서는 유지보수하면서 계속 업데이트합니다.**

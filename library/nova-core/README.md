# nova-core

프레임워크에 의존하지 않는 공통 모델.

- `ApiResponse<T>`: 공통 응답 포맷 (`success`, `code`, `message`, `data`, `timestamp`)
- `ErrorCode` / `CommonErrorCode` / `BaseException`: 에러 코드 규약과 베이스 예외
- `BaseCode` / `EnumUtils`: 코드성 Enum(`XxxCode`) 규약
- `UuidGenerators.v7()`: 외부 노출용 UUID v7 (시간순 정렬)
- `AuthHeaders`: Gateway → 서비스 인증 헤더 이름 (`X-Member-Uuid`, `X-Member-Role`)

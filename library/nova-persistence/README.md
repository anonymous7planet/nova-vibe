# nova-persistence

JPA 공통 영속성 계층. 의존성만 추가하면 JPA Auditing이 켜진다.

- `BaseEntity`: `createdAt`, `updatedAt` 자동 기록
- `AbstractCodeConverter`: `XxxCode` Enum ↔ DB code 컬럼 변환 베이스

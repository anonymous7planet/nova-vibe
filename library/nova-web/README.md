# nova-web

Servlet(Web MVC) 서비스 공통 웹 계층. 의존성만 추가하면 자동 설정된다.

- `GlobalExceptionHandler`: `BaseException`, 검증 오류 등 모든 예외를 `ApiResponse`로 변환
- `spring-boot-starter-webmvc`, `spring-boot-starter-validation`을 함께 제공(api)

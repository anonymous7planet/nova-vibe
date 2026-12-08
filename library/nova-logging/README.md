# nova-logging

요청 추적용 traceId. 의존성만 추가하면 자동 설정된다.

- `TraceIdFilter`: `X-Trace-Id` 헤더 → MDC `traceId` (없으면 생성), 응답 헤더로도 반환
- 로그 패턴은 config-repo `application.yml`의 `logging.pattern.level`에서 `%X{traceId}`로 출력
- nova-client의 Feign 인터셉터가 같은 헤더로 다음 서비스에 전파

# nova-client

서비스 간 통신(OpenFeign) 공통 설정. 의존성만 추가하면 자동 설정된다.
서비스에서는 `@EnableFeignClients`만 선언하면 된다.

- `TraceIdRequestInterceptor`: MDC `traceId`를 `X-Trace-Id` 헤더로 전파
- `FeignErrorDecoder`: 원격 오류 응답 → `BaseException`
- LoadBalancer 포함 → `@FeignClient(name = "nova-xxx-service")`로 Eureka 기반 호출

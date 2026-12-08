package com.nova.anonymousplanet.order.infrastructure.client.user;

import com.nova.anonymousplanet.core.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * nova-user-service 내부 API 호출 클라이언트. name은 Eureka에 등록된 spring.application.name.
 */
@FeignClient(name = "nova-user-service")
public interface UserClient {

    @GetMapping("/internal/users/{memberUuid}")
    ApiResponse<UserClientResponseDto> getUser(@PathVariable("memberUuid") UUID memberUuid);
}

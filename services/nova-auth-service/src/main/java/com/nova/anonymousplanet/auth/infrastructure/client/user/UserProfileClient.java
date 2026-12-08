package com.nova.anonymousplanet.auth.infrastructure.client.user;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

/**
 * user-service 내부 API 호출 클라이언트 (/internal/** 는 Gateway에 노출되지 않는다).
 */
@FeignClient(name = "nova-user-service")
public interface UserProfileClient {

    @PostMapping("/internal/users")
    void createProfile(@RequestBody CreateProfileRequest request);

    record CreateProfileRequest(UUID memberUuid, String email, String name) {
    }
}

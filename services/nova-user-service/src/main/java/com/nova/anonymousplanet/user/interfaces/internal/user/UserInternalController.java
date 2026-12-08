package com.nova.anonymousplanet.user.interfaces.internal.user;

import com.nova.anonymousplanet.core.response.ApiResponse;
import com.nova.anonymousplanet.user.application.user.UserCommandService;
import com.nova.anonymousplanet.user.application.user.UserQueryService;
import com.nova.anonymousplanet.user.interfaces.internal.user.dto.UserProfileCreateRequestDto;
import com.nova.anonymousplanet.user.interfaces.rest.user.dto.UserResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * 서비스 간 내부 API (auth-service, order-service가 Feign으로 호출).
 * Gateway 라우트에 /internal/** 가 없으므로 외부에서는 접근할 수 없다.
 */
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class UserInternalController {

    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponseDto> createProfile(@Valid @RequestBody UserProfileCreateRequestDto request) {
        return ApiResponse.ok(userCommandService.createProfile(request));
    }

    @GetMapping("/{memberUuid}")
    public ApiResponse<UserResponseDto> getUser(@PathVariable UUID memberUuid) {
        return ApiResponse.ok(userQueryService.getUser(memberUuid));
    }
}

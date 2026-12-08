package com.nova.anonymousplanet.user.interfaces.rest.user;

import com.nova.anonymousplanet.core.response.ApiResponse;
import com.nova.anonymousplanet.security.authentication.AuthMember;
import com.nova.anonymousplanet.user.application.user.UserQueryService;
import com.nova.anonymousplanet.user.interfaces.rest.user.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * 외부(Gateway 경유) API. 모두 인증 필요.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserQueryService userQueryService;

    @GetMapping("/me")
    public ApiResponse<UserResponseDto> getMe(@AuthenticationPrincipal AuthMember member) {
        return ApiResponse.ok(userQueryService.getUser(member.memberUuid()));
    }

    @GetMapping("/{memberUuid}")
    public ApiResponse<UserResponseDto> getUser(@PathVariable UUID memberUuid) {
        return ApiResponse.ok(userQueryService.getUser(memberUuid));
    }
}

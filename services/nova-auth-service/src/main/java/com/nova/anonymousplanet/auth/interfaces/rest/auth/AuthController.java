package com.nova.anonymousplanet.auth.interfaces.rest.auth;

import com.nova.anonymousplanet.auth.application.auth.AuthCommandService;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.LoginRequestDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.SignupRequestDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.SignupResponseDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.TokenRefreshRequestDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.TokenResponseDto;
import com.nova.anonymousplanet.core.response.ApiResponse;
import com.nova.anonymousplanet.security.authentication.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthCommandService authCommandService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SignupResponseDto> signup(@Valid @RequestBody SignupRequestDto request) {
        return ApiResponse.ok(authCommandService.signup(request));
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ApiResponse.ok(authCommandService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponseDto> refresh(@Valid @RequestBody TokenRefreshRequestDto request) {
        return ApiResponse.ok(authCommandService.refresh(request.refreshToken()));
    }

    /** 인증 필요 (Gateway가 넣어준 X-Member-Uuid) */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal AuthMember member) {
        authCommandService.logout(member.memberUuid());
        return ApiResponse.ok();
    }
}

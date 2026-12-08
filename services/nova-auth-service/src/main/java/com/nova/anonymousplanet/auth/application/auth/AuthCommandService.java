package com.nova.anonymousplanet.auth.application.auth;

import com.nova.anonymousplanet.auth.domain.member.AuthErrorCode;
import com.nova.anonymousplanet.auth.domain.member.MemberEntity;
import com.nova.anonymousplanet.auth.domain.member.MemberRepository;
import com.nova.anonymousplanet.auth.domain.member.UserProfilePort;
import com.nova.anonymousplanet.auth.domain.token.RefreshTokenEntity;
import com.nova.anonymousplanet.auth.domain.token.RefreshTokenRepository;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.LoginRequestDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.SignupRequestDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.SignupResponseDto;
import com.nova.anonymousplanet.auth.interfaces.rest.auth.dto.TokenResponseDto;
import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 회원가입 / 로그인 / 토큰 재발급 / 로그아웃.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AuthCommandService {

    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserProfilePort userProfilePort;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenGenerator refreshTokenGenerator;

    /**
     * 계정을 만들고 user-service에 프로필을 생성한다.
     * 프로필 생성이 실패하면 예외가 전파돼 계정 저장도 롤백된다.
     */
    public SignupResponseDto signup(SignupRequestDto request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BaseException(AuthErrorCode.DUPLICATE_EMAIL);
        }
        MemberEntity member = memberRepository.save(MemberEntity.builder()
                .email(request.email())
                .encodedPassword(passwordEncoder.encode(request.password()))
                .build());

        userProfilePort.createProfile(member.getUuid(), member.getEmail(), request.name());
        log.info("[Signup] memberUuid={}", member.getUuid());
        return new SignupResponseDto(member.getUuid(), member.getEmail());
    }

    public TokenResponseDto login(LoginRequestDto request) {
        MemberEntity member = memberRepository.findByEmail(request.email())
                .filter(m -> passwordEncoder.matches(request.password(), m.getPassword()))
                .orElseThrow(() -> new BaseException(AuthErrorCode.INVALID_CREDENTIALS));
        if (!member.isActive()) {
            throw new BaseException(AuthErrorCode.MEMBER_NOT_ACTIVE);
        }
        return issueTokens(member);
    }

    /**
     * Refresh Token rotation: 사용한 토큰은 삭제하고 새 토큰 쌍을 발급한다.
     */
    public TokenResponseDto refresh(String rawRefreshToken) {
        RefreshTokenEntity saved = refreshTokenRepository.findByTokenHash(refreshTokenGenerator.hash(rawRefreshToken))
                .orElseThrow(() -> new BaseException(AuthErrorCode.INVALID_REFRESH_TOKEN));
        refreshTokenRepository.delete(saved);

        if (saved.isExpired(LocalDateTime.now())) {
            throw new BaseException(AuthErrorCode.INVALID_REFRESH_TOKEN);
        }
        MemberEntity member = memberRepository.findById(saved.getMemberId())
                .filter(MemberEntity::isActive)
                .orElseThrow(() -> new BaseException(AuthErrorCode.MEMBER_NOT_ACTIVE));
        return issueTokens(member);
    }

    /**
     * 해당 회원의 모든 Refresh Token을 폐기한다. (Access Token은 만료 시까지 유효)
     */
    public void logout(UUID memberUuid) {
        memberRepository.findByUuid(memberUuid)
                .ifPresent(member -> refreshTokenRepository.deleteAllByMemberId(member.getId()));
    }

    private TokenResponseDto issueTokens(MemberEntity member) {
        String accessToken = jwtTokenProvider.createAccessToken(member.getUuid(), member.getRole().name());
        String rawRefreshToken = refreshTokenGenerator.generate();

        refreshTokenRepository.save(RefreshTokenEntity.builder()
                .memberId(member.getId())
                .tokenHash(refreshTokenGenerator.hash(rawRefreshToken))
                .expiresAt(LocalDateTime.now().plus(jwtTokenProvider.getProperties().refreshTokenValidity()))
                .build());

        return TokenResponseDto.bearer(accessToken, jwtTokenProvider.getAccessTokenValiditySeconds(),
                rawRefreshToken, member.getUuid());
    }
}

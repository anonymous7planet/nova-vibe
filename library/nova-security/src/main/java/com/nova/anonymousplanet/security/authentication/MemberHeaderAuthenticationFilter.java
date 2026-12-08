package com.nova.anonymousplanet.security.authentication;

import com.nova.anonymousplanet.core.auth.AuthHeaders;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Gateway가 JWT를 검증한 뒤 넣어준 X-Member-Uuid / X-Member-Role 헤더로 인증 객체를 만든다.
 *
 * <p>⚠️ 이 헤더를 믿으려면 서비스가 Gateway를 통해서만 호출돼야 한다.
 * 운영에서는 서비스 포트를 외부에 노출하지 않는다(내부 네트워크 전용).</p>
 */
@Slf4j
public class MemberHeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String memberUuid = request.getHeader(AuthHeaders.MEMBER_UUID);
        String role = request.getHeader(AuthHeaders.MEMBER_ROLE);

        if (StringUtils.hasText(memberUuid) && StringUtils.hasText(role)) {
            try {
                AuthMember principal = new AuthMember(UUID.fromString(memberUuid), role);
                var authentication = UsernamePasswordAuthenticationToken.authenticated(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (IllegalArgumentException e) {
                log.warn("[Auth] 잘못된 {} 헤더: {}", AuthHeaders.MEMBER_UUID, memberUuid);
            }
        }
        chain.doFilter(request, response);
    }
}

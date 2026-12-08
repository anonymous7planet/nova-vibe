package com.nova.anonymousplanet.security.config;

import com.nova.anonymousplanet.security.authentication.MemberHeaderAuthenticationFilter;
import com.nova.anonymousplanet.security.handler.SecurityErrorResponder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * MSA 서비스 기본 보안 설정 (Stateless REST API).
 *
 * <ul>
 *   <li>인증: Gateway가 넣어준 X-Member-Uuid / X-Member-Role 헤더 → {@code AuthMember}</li>
 *   <li>허용: actuator health/info, h2-console, /internal/** (서비스 간 내부 호출, Gateway 미노출)
 *       + 서비스별 nova.security.permit-all-paths</li>
 *   <li>그 외 모든 요청은 인증 필요. 실패 시 ApiResponse(401 C002 / 403 C003)</li>
 * </ul>
 * 서비스에서 SecurityFilterChain 빈을 직접 정의하면 이 기본 설정 대신 그쪽이 사용된다.
 */
@AutoConfiguration(beforeName = {
        "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
        "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration"
})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableWebSecurity
@EnableConfigurationProperties(NovaSecurityProperties.class)
public class NovaSecurityAutoConfiguration {

    private static final List<String> DEFAULT_PERMIT_ALL_PATHS = List.of(
            "/actuator/health/**", "/actuator/info", "/h2-console/**", "/internal/**", "/error");

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder.class)
    public PasswordEncoder passwordEncoder() {
        // {bcrypt} 접두사를 붙여 저장 → 나중에 알고리즘을 바꿔도 기존 해시 검증 가능
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    public SecurityFilterChain novaSecurityFilterChain(HttpSecurity http, NovaSecurityProperties properties,
                                                       JsonMapper jsonMapper) throws Exception {
        List<String> permitAll = new ArrayList<>(DEFAULT_PERMIT_ALL_PATHS);
        permitAll.addAll(properties.permitAllPaths());
        SecurityErrorResponder errorResponder = new SecurityErrorResponder(jsonMapper);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())) // H2 콘솔(iframe)
                .addFilterBefore(new MemberHeaderAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errorResponder.authenticationEntryPoint())
                        .accessDeniedHandler(errorResponder.accessDeniedHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(permitAll.toArray(String[]::new)).permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}

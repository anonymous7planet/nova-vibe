package com.nova.anonymousplanet.auth;

import com.nova.anonymousplanet.auth.domain.member.UserProfilePort;
import com.nova.anonymousplanet.core.auth.AuthHeaders;
import com.nova.anonymousplanet.jwt.JwtTokenProvider;
import com.nova.anonymousplanet.jwt.TokenClaims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "nova.jwt.secret=bm92YS1sb2NhbC1kZXYtand0LXNlY3JldC1rZXktMzJieXRlcyEhIQ==",
        "nova.security.permit-all-paths=/api/auth/signup,/api/auth/login,/api/auth/refresh"
})
@AutoConfigureMockMvc
class AuthServiceApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    /** user-service 프로필 생성(Feign)은 목으로 대체 */
    @MockitoBean
    UserProfilePort userProfilePort;

    @Test
    void signup_login_refresh_logout() throws Exception {
        // 회원가입 → 외부 ID(UUID v7) 반환, user-service 프로필 생성 호출
        JsonNode signup = body(postJson("/api/auth/signup", """
                {"email": "nova@example.com", "password": "password123!", "name": "노바"}
                """).andExpect(status().isCreated()));
        UUID memberUuid = UUID.fromString(signup.at("/data/memberUuid").asString());
        assertThat(memberUuid.version()).isEqualTo(7);
        verify(userProfilePort).createProfile(eq(memberUuid), eq("nova@example.com"), eq("노바"));

        // 로그인 → Access Token sub = memberUuid
        JsonNode login = body(postJson("/api/auth/login", """
                {"email": "nova@example.com", "password": "password123!"}
                """).andExpect(status().isOk()));
        TokenClaims claims = jwtTokenProvider.parse(login.at("/data/accessToken").asString());
        assertThat(claims.memberUuid()).isEqualTo(memberUuid);
        assertThat(claims.role()).isEqualTo("USER");
        String refreshToken = login.at("/data/refreshToken").asString();

        // 재발급 → 새 Refresh Token, 기존 토큰은 재사용 불가(rotation)
        JsonNode refreshed = body(postJson("/api/auth/refresh", "{\"refreshToken\": \"" + refreshToken + "\"}")
                .andExpect(status().isOk()));
        String newRefreshToken = refreshed.at("/data/refreshToken").asString();
        assertThat(newRefreshToken).isNotEqualTo(refreshToken);
        postJson("/api/auth/refresh", "{\"refreshToken\": \"" + refreshToken + "\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("A003"));

        // 로그아웃 → 남은 Refresh Token 폐기
        mockMvc.perform(post("/api/auth/logout")
                        .header(AuthHeaders.MEMBER_UUID, memberUuid.toString())
                        .header(AuthHeaders.MEMBER_ROLE, "USER"))
                .andExpect(status().isOk());
        postJson("/api/auth/refresh", "{\"refreshToken\": \"" + newRefreshToken + "\"}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_wrongPassword() throws Exception {
        postJson("/api/auth/signup", """
                {"email": "wrong@example.com", "password": "password123!", "name": "노바"}
                """).andExpect(status().isCreated());

        postJson("/api/auth/login", """
                {"email": "wrong@example.com", "password": "nope-nope"}
                """)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("A001"));
    }

    @Test
    void signup_duplicateEmail() throws Exception {
        String body = """
                {"email": "dup@example.com", "password": "password123!", "name": "노바"}
                """;
        postJson("/api/auth/signup", body).andExpect(status().isCreated());
        postJson("/api/auth/signup", body)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("A002"));
    }

    @Test
    void logout_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("C002"));
    }

    private ResultActions postJson(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private JsonNode body(ResultActions result) throws Exception {
        return jsonMapper.readTree(result.andReturn().getResponse().getContentAsString());
    }
}

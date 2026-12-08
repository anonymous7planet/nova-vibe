package com.nova.anonymousplanet.user;

import com.nova.anonymousplanet.core.auth.AuthHeaders;
import com.nova.anonymousplanet.core.id.UuidGenerators;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class UserServiceApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createProfile_internal_then_getMe() throws Exception {
        UUID memberUuid = UuidGenerators.v7();

        // auth-service가 호출하는 내부 API (인증 헤더 없음)
        mockMvc.perform(post("/internal/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberUuid": "%s", "email": "nova@example.com", "name": "노바"}
                                """.formatted(memberUuid)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.data.memberUuid").value(memberUuid.toString()))
                .andExpect(jsonPath("$.data.id").doesNotExist());

        // Gateway가 넣어준 인증 헤더로 내 프로필 조회
        mockMvc.perform(get("/api/users/me")
                        .header(AuthHeaders.MEMBER_UUID, memberUuid.toString())
                        .header(AuthHeaders.MEMBER_ROLE, "USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("nova@example.com"))
                .andExpect(jsonPath("$.data.createdAt").exists());
    }

    @Test
    void getMe_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("C002"));
    }

    @Test
    void getUnknownUser_returnsErrorResponse() throws Exception {
        mockMvc.perform(get("/api/users/" + UuidGenerators.v7())
                        .header(AuthHeaders.MEMBER_UUID, UuidGenerators.v7().toString())
                        .header(AuthHeaders.MEMBER_ROLE, "USER"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("U001"));
    }

    @Test
    void createProfile_invalidInput_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/internal/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "not-an-email", "name": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("C001"));
    }
}

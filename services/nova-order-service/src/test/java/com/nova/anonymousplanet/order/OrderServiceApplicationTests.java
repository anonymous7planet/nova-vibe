package com.nova.anonymousplanet.order;

import com.nova.anonymousplanet.core.auth.AuthHeaders;
import com.nova.anonymousplanet.core.id.UuidGenerators;
import com.nova.anonymousplanet.order.domain.order.UserPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class OrderServiceApplicationTests {

    @Autowired
    MockMvc mockMvc;

    /** user-service 호출(Feign)은 포트를 목으로 대체 */
    @MockitoBean
    UserPort userPort;

    @Test
    void createOrder_andOnlyOwnerCanRead() throws Exception {
        UUID me = UuidGenerators.v7();
        given(userPort.findUser(me)).willReturn(Optional.of(new UserPort.OrderUserInfo(me, "노바")));

        mockMvc.perform(as(me, post("/api/orders"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productName": "우주선", "quantity": 2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.memberUuid").value(me.toString()))
                .andExpect(jsonPath("$.data.userName").value("노바"))
                .andExpect(jsonPath("$.data.status").value("CREATED"));

        mockMvc.perform(as(me, get("/api/orders")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        // 다른 회원은 내 주문을 볼 수 없다
        mockMvc.perform(as(UuidGenerators.v7(), get("/api/orders/1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("O001"));
    }

    @Test
    void createOrder_unknownUser_returnsBadRequest() throws Exception {
        UUID ghost = UuidGenerators.v7();
        given(userPort.findUser(ghost)).willReturn(Optional.empty());

        mockMvc.perform(as(ghost, post("/api/orders"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productName": "우주선", "quantity": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("O002"));
    }

    @Test
    void createOrder_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productName\": \"우주선\", \"quantity\": 1}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("C002"));
    }

    /** Gateway가 JWT 검증 후 넣어주는 헤더를 흉내낸다 */
    private static MockHttpServletRequestBuilder as(UUID memberUuid, MockHttpServletRequestBuilder builder) {
        return builder.header(AuthHeaders.MEMBER_UUID, memberUuid.toString())
                .header(AuthHeaders.MEMBER_ROLE, "USER");
    }
}

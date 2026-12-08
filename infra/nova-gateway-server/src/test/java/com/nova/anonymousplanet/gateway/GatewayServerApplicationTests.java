package com.nova.anonymousplanet.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "nova.jwt.secret=bm92YS1sb2NhbC1kZXYtand0LXNlY3JldC1rZXktMzJieXRlcyEhIQ=="
})
class GatewayServerApplicationTests {

    @Test
    void contextLoads() {
    }
}

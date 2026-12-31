package com.cpn;

import com.intuit.karate.junit5.Karate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "management.health.elasticsearch.enabled=false",
        "management.health.redis.enabled=false"
})
class CpnKarateTest {

    @LocalServerPort
    private int port;

    @Karate.Test
    Karate cpnApi() {
        System.setProperty("karate.baseUrl", "http://localhost:" + port);
        return Karate.run("classpath:karate/cpn.feature");
    }
}

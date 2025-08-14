package com.example.apigateway;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutesTests {

    @LocalServerPort
    int port;

    private static MockWebServer backend;

    @Autowired
    private WebTestClient webTestClient;

    @BeforeAll
    static void startBackend() throws Exception {
        backend = new MockWebServer();
        backend.start();
    }

    @AfterAll
    static void stopBackend() throws Exception {
        if (backend != null) backend.shutdown();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("eureka.client.enabled", () -> false);
        r.add("spring.cloud.gateway.server.webflux.discovery.locator.enabled", () -> false);
        r.add("spring.cloud.gateway.server.webflux.routes[0].id", () -> "test");
        r.add("spring.cloud.gateway.server.webflux.routes[0].uri", () -> backend.url("/").toString());
        r.add("spring.cloud.gateway.server.webflux.routes[0].predicates[0]", () -> "Path=/test/**");
    }

    @Test
    void proxiesToMockBackend() {
        backend.enqueue(new MockResponse().setBody("{\"ok\":true}").addHeader("Content-Type","application/json"));

        webTestClient.get().uri("/test/123")
                .exchange()
                .expectStatus().is2xxSuccessful();
    }
}

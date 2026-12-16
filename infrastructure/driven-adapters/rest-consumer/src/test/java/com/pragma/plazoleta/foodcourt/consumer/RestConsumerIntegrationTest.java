package com.pragma.plazoleta.foodcourt.consumer;

import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.http.clients.read-timeout=30s",
        "adapter.users.users-path=/api/v1/users",
        "adapter.messaging.url=http://localhost:8083",
        "adapter.messaging.sms-path=/api/v1/sms",
        "adapter.traceability.url=http://localhost:8084",
        "adapter.traceability.traces-path=/api/v1/traces"
})
class RestConsumerIntegrationTest {

    private static final MockWebServer USERS_SERVER = new MockWebServer();
    private static final String OWNER_JSON = "{\"id\": 5, \"name\": \"Ana\", \"role\": \"OWNER\"}";

    @Autowired
    private UserGateway userGateway;

    @BeforeAll
    static void startUsersServer() throws IOException {
        USERS_SERVER.start();
    }

    @AfterAll
    static void stopUsersServer() {
        USERS_SERVER.close();
    }

    @DynamicPropertySource
    static void usersServiceUrl(DynamicPropertyRegistry registry) {
        registry.add("adapter.users.url", () -> USERS_SERVER.url("/").toString());
    }

    @Test
    void shouldFindUserThroughUsersServiceAtConfiguredUrl() {
        USERS_SERVER.enqueue(new MockResponse.Builder()
                .code(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(OWNER_JSON)
                .build());

        assertThat(userGateway.findById(5L))
                .get()
                .extracting(User::getId, User::getRole)
                .containsExactly(5L, Role.OWNER);
    }
}

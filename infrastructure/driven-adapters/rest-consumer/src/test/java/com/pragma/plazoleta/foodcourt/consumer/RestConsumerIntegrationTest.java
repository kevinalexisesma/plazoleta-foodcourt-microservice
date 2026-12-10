package com.pragma.plazoleta.foodcourt.consumer;

import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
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
import org.springframework.web.client.ResourceAccessException;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.http.clients.read-timeout=2s")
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

    private static MockResponse.Builder ownerResponse() {
        return new MockResponse.Builder()
                .code(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(OWNER_JSON);
    }

    @Test
    void shouldFindUserThroughUsersServiceAtConfiguredUrl() {
        USERS_SERVER.enqueue(ownerResponse().build());

        assertThat(userGateway.findById(5L))
                .get()
                .extracting(User::getId, User::getRole)
                .containsExactly(5L, "OWNER");
    }

    @Test
    void shouldApplyConfiguredReadTimeout() {
        USERS_SERVER.enqueue(ownerResponse().headersDelay(4, TimeUnit.SECONDS).build());

        assertThatThrownBy(() -> userGateway.findById(5L))
                .isInstanceOf(ExternalServiceException.class)
                .hasCauseInstanceOf(ResourceAccessException.class);
    }
}

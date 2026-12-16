package com.pragma.plazoleta.foodcourt.consumer.config;

import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class RestConsumerConfigTest {

    @Test
    void shouldSendRequestsToConfiguredUsersUrl() throws IOException, InterruptedException {
        try (MockWebServer usersServer = new MockWebServer()) {
            usersServer.start();
            usersServer.enqueue(new MockResponse.Builder().code(204).build());
            RestConsumerConfig config = new RestConsumerConfig(
                    usersServer.url("/").toString(), "http://localhost:8083", "http://localhost:8084");

            RestClient userRestClient = config.userRestClient(RestClient.builder());
            userRestClient.get().uri("/health").retrieve().toBodilessEntity();

            RecordedRequest request = usersServer.takeRequest(1, TimeUnit.SECONDS);
            assertThat(request).isNotNull();
            assertThat(request.getTarget()).isEqualTo("/health");
        }
    }
}

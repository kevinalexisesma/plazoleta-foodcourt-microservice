package com.pragma.plazoleta.foodcourt.consumer.user;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRestConsumerTest {

    private static final Long USER_ID = 5L;
    private static final String USERS_PATH = "/api/v1/users";
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(2);
    private static final String USER_JSON = """
            {
              "id": 5,
              "name": "Ana",
              "lastName": "Diaz",
              "identityDocument": "1090123456",
              "cellPhone": "+573005698325",
              "birthDate": "1995-04-10",
              "email": "ana.diaz@mail.com",
              "role": "OWNER"
            }
            """;
    private static final String NOT_FOUND_JSON = """
            {
              "type": "about:blank",
              "title": "Not Found",
              "status": 404,
              "detail": "User 5 not found",
              "instance": "/api/v1/users/5"
            }
            """;

    private MockWebServer usersServer;
    private UserRestConsumer userRestConsumer;

    @BeforeEach
    void setUp() throws IOException {
        usersServer = new MockWebServer();
        usersServer.start();
        userRestConsumer = new UserRestConsumer(restClientFor(usersServer.url("/").toString()), USERS_PATH);
    }

    @AfterEach
    void tearDown() {
        usersServer.close();
    }

    private static RestClient restClientFor(String baseUrl) {
        return restClientFor(baseUrl, new JdkClientHttpRequestFactory());
    }

    private static RestClient restClientWithReadTimeoutFor(String baseUrl) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(READ_TIMEOUT);
        return restClientFor(baseUrl, requestFactory);
    }

    private static RestClient restClientFor(String baseUrl, JdkClientHttpRequestFactory requestFactory) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    private static MockResponse jsonResponse(int status, String contentType, String body) {
        return new MockResponse.Builder()
                .code(status)
                .setHeader(HttpHeaders.CONTENT_TYPE, contentType)
                .body(body)
                .build();
    }

    @Test
    void shouldReturnUserWithIdAndRoleWhenUsersServiceFindsIt() throws InterruptedException {
        usersServer.enqueue(jsonResponse(200, MediaType.APPLICATION_JSON_VALUE, USER_JSON));

        Optional<User> user = userRestConsumer.findById(USER_ID);

        assertThat(user).get().extracting(User::getId, User::getRole).containsExactly(USER_ID, Role.OWNER);
        RecordedRequest request = usersServer.takeRequest();
        assertThat(request.getMethod()).isEqualTo("GET");
        assertThat(request.getTarget()).isEqualTo("/api/v1/users/5");
        assertThat(request.getHeaders().get(HttpHeaders.ACCEPT)).isEqualTo(MediaType.APPLICATION_JSON_VALUE);
    }

    @Test
    void shouldReturnEmptyWhenUsersServiceRespondsNotFound() {
        usersServer.enqueue(jsonResponse(404, MediaType.APPLICATION_PROBLEM_JSON_VALUE, NOT_FOUND_JSON));

        Optional<User> user = userRestConsumer.findById(USER_ID);

        assertThat(user).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 401, 403, 500, 503})
    void shouldThrowExternalServiceWhenUsersServiceRespondsWithAnotherError(int status) {
        usersServer.enqueue(jsonResponse(status, MediaType.APPLICATION_PROBLEM_JSON_VALUE, "{}"));

        assertThatThrownBy(() -> userRestConsumer.findById(USER_ID))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage(ErrorMessage.USER_SERVICE_UNAVAILABLE.format())
                .hasCauseInstanceOf(RestClientResponseException.class);
    }

    @Test
    void shouldThrowExternalServiceWhenResponseBodyIsNotValidJson() {
        usersServer.enqueue(jsonResponse(200, MediaType.APPLICATION_JSON_VALUE, "{not json"));

        assertThatThrownBy(() -> userRestConsumer.findById(USER_ID))
                .isInstanceOf(ExternalServiceException.class)
                .hasCauseInstanceOf(RestClientException.class);
    }

    @Test
    void shouldThrowExternalServiceWhenUsersServiceTakesLongerThanReadTimeout() {
        UserRestConsumer consumerWithReadTimeout = new UserRestConsumer(
                restClientWithReadTimeoutFor(usersServer.url("/").toString()), USERS_PATH);
        usersServer.enqueue(new MockResponse.Builder()
                .code(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(USER_JSON)
                .headersDelay(4, TimeUnit.SECONDS)
                .build());

        assertThatThrownBy(() -> consumerWithReadTimeout.findById(USER_ID))
                .isInstanceOf(ExternalServiceException.class)
                .hasCauseInstanceOf(ResourceAccessException.class);
    }

    @Test
    void shouldThrowExternalServiceWhenUsersServiceIsDown() {
        String stoppedServerUrl = usersServer.url("/").toString();
        usersServer.close();
        UserRestConsumer consumerOfStoppedServer = new UserRestConsumer(restClientFor(stoppedServerUrl), USERS_PATH);

        assertThatThrownBy(() -> consumerOfStoppedServer.findById(USER_ID))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage(ErrorMessage.USER_SERVICE_UNAVAILABLE.format())
                .hasCauseInstanceOf(ResourceAccessException.class);
    }
}

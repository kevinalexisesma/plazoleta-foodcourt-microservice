package com.pragma.plazoleta.foodcourt.consumer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConsumerConfig {

    public static final String USER_REST_CLIENT = "userRestClient";
    public static final String MESSAGING_REST_CLIENT = "messagingRestClient";
    public static final String TRACEABILITY_REST_CLIENT = "traceabilityRestClient";

    private final String usersUrl;
    private final String messagingUrl;
    private final String traceabilityUrl;

    public RestConsumerConfig(@Value("${adapter.users.url}") String usersUrl,
                              @Value("${adapter.messaging.url}") String messagingUrl,
                              @Value("${adapter.traceability.url}") String traceabilityUrl) {
        this.usersUrl = usersUrl;
        this.messagingUrl = messagingUrl;
        this.traceabilityUrl = traceabilityUrl;
    }

    @Bean(USER_REST_CLIENT)
    public RestClient userRestClient(RestClient.Builder builder) {
        return restClientFor(builder, usersUrl);
    }

    @Bean(MESSAGING_REST_CLIENT)
    public RestClient messagingRestClient(RestClient.Builder builder) {
        return restClientFor(builder, messagingUrl);
    }

    @Bean(TRACEABILITY_REST_CLIENT)
    public RestClient traceabilityRestClient(RestClient.Builder builder) {
        return restClientFor(builder, traceabilityUrl);
    }

    private static RestClient restClientFor(RestClient.Builder builder, String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .requestInterceptor(new BearerTokenForwardingInterceptor())
                .build();
    }
}

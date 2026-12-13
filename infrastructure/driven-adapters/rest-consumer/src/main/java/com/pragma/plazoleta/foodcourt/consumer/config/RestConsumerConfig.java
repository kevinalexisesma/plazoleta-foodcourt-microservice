package com.pragma.plazoleta.foodcourt.consumer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConsumerConfig {

    private final String usersUrl;

    public RestConsumerConfig(@Value("${adapter.users.url}") String usersUrl) {
        this.usersUrl = usersUrl;
    }

    @Bean
    public RestClient userRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl(usersUrl)
                .requestInterceptor(new BearerTokenForwardingInterceptor())
                .build();
    }
}

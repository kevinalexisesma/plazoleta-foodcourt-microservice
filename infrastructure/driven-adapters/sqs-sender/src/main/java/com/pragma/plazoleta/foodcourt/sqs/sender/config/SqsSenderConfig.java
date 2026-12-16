package com.pragma.plazoleta.foodcourt.sqs.sender.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

import java.net.URI;
import java.time.Duration;

@Configuration
public class SqsSenderConfig {

    private final String region;
    private final String endpoint;
    private final Duration apiCallTimeout;

    public SqsSenderConfig(@Value("${adapter.sqs.region}") String region,
                           @Value("${adapter.sqs.endpoint}") String endpoint,
                           @Value("${adapter.sqs.api-call-timeout}") Duration apiCallTimeout) {
        this.region = region;
        this.endpoint = endpoint;
        this.apiCallTimeout = apiCallTimeout;
    }

    @Bean
    public SqsClient sqsClient() {
        SqsClientBuilder builder = SqsClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(configuration -> configuration.apiCallTimeout(apiCallTimeout));
        if (!endpoint.isBlank()) {
            builder.endpointOverride(URI.create(endpoint));
        }
        return builder.build();
    }
}

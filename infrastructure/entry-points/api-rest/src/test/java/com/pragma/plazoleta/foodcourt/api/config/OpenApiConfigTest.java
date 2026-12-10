package com.pragma.plazoleta.foodcourt.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void shouldDescribeFoodCourtApi() {
        OpenAPI openApi = new OpenApiConfig().foodCourtOpenApi();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Plazoleta - Food court microservice");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("v1");
        assertThat(openApi.getInfo().getDescription()).isNotBlank();
    }
}

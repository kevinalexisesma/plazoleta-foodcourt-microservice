package com.pragma.plazoleta.foodcourt.api.config;

import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.error.SecurityErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.RequestBodyReader;
import com.pragma.plazoleta.foodcourt.api.handler.RestaurantHandler;
import com.pragma.plazoleta.foodcourt.api.router.RestaurantRouterRest;
import com.pragma.plazoleta.foodcourt.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid.GetRestaurantByIdUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listrestaurants.ListRestaurantsUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
        classes = OpenApiDocumentationTest.DocumentationTestApplication.class,
        properties = "jwt.secret=documentation-test-secret-with-32-bytes"
)
class OpenApiDocumentationTest {

    private static final String CREATE_RESTAURANT_OPERATION = "$.paths['/api/v1/restaurants'].post";

    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;

    @MockitoBean
    private GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    @MockitoBean
    private ListRestaurantsUseCase listRestaurantsUseCase;

    @Autowired
    private WebApplicationContext context;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void shouldDocumentCreateRestaurantOperation() {
        client.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Plazoleta - Food court microservice")
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".operationId").isEqualTo("createRestaurant")
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['201']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".security[0].bearerAuth").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['400']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['401']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['403']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['409']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['500']").exists()
                .jsonPath(CREATE_RESTAURANT_OPERATION + ".responses['503']").exists()
                .jsonPath("$.components.schemas.CreateRestaurantRequest.properties.ownerId").exists()
                .jsonPath("$.components.schemas.CreateRestaurantRequest.properties.id").doesNotExist()
                .jsonPath("$.components.schemas.RestaurantResponse.properties.id").exists()
                .jsonPath("$.components.securitySchemes.bearerAuth.scheme").isEqualTo("bearer")
                .jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").isEqualTo("JWT");
    }

    @Test
    void shouldServeSwaggerUi() {
        client.get()
                .uri("/swagger-ui/index.html")
                .exchange()
                .expectStatus().isOk();
    }

    @Configuration
    @EnableAutoConfiguration
    @Import({
            RestaurantRouterRest.class,
            RestaurantHandler.class,
            RequestBodyReader.class,
            GlobalErrorHandler.class,
            SecurityErrorHandler.class,
            SecurityConfig.class,
            OpenApiConfig.class
    })
    static class DocumentationTestApplication {
    }
}

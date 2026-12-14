package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.RequestBodyReader;
import com.pragma.plazoleta.foodcourt.api.handler.RestaurantHandler;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid.GetRestaurantByIdUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listrestaurants.ListRestaurantsUseCase;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.ConnectException;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantRouterRestTest {

    private static final String RESTAURANT_JSON = """
            {
              "name": "Restaurante El Sabor",
              "address": "Calle 10 # 5-20",
              "nit": "900123456",
              "phone": "+573005698325",
              "logoUrl": "https://cdn.example.com/logos/el-sabor.png",
              "ownerId": 2
            }
            """;
    private static final String RESTAURANT_WITH_ID_JSON = """
            {
              "id": 99,
              "name": "Restaurante El Sabor",
              "address": "Calle 10 # 5-20",
              "nit": "900123456",
              "phone": "+573005698325",
              "logoUrl": "https://cdn.example.com/logos/el-sabor.png",
              "ownerId": 2
            }
            """;
    private static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error occurred";

    @Mock
    private CreateRestaurantUseCase createRestaurantUseCase;

    @Mock
    private GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    @Mock
    private ListRestaurantsUseCase listRestaurantsUseCase;

    @Captor
    private ArgumentCaptor<Restaurant> restaurantCaptor;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RequestBodyReader requestBodyReader = new RequestBodyReader(
                Validation.buildDefaultValidatorFactory().getValidator());
        RestaurantHandler restaurantHandler = new RestaurantHandler(
                createRestaurantUseCase, getRestaurantByIdUseCase, listRestaurantsUseCase, requestBodyReader);
        RestaurantRouterRest restaurantRouterRest = new RestaurantRouterRest();
        mockMvc = MockMvcBuilders
                .routerFunctions(restaurantRouterRest.restaurantRoutes(restaurantHandler, new GlobalErrorHandler()))
                .build();
    }

    private static Restaurant savedRestaurant() {
        return Restaurant.builder()
                .id(1L)
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit("900123456")
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();
    }

    private static Stream<Arguments> errorsAndExpectedResponse() {
        String userServiceUnavailable = ErrorMessage.USER_SERVICE_UNAVAILABLE.format();
        return Stream.of(
                Arguments.of(new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format("name")), 400,
                        "name is required"),
                Arguments.of(new DomainValidationException(ErrorMessage.OWNER_NOT_FOUND.format(2L)), 400,
                        "User 2 does not exist"),
                Arguments.of(new DomainValidationException(ErrorMessage.USER_IS_NOT_OWNER.format(2L)), 400,
                        "User 2 does not have the owner role"),
                Arguments.of(new AlreadyExistsException(ErrorMessage.NIT_ALREADY_EXISTS.format()), 409,
                        "This NIT is already registered"),
                Arguments.of(new ExternalServiceException(userServiceUnavailable, new ConnectException("refused")),
                        503, userServiceUnavailable),
                Arguments.of(new IllegalStateException("Database is down"), 500, UNEXPECTED_ERROR_DETAIL)
        );
    }

    @Test
    void shouldCreateRestaurantAndReturnCreatedWithLocation() throws Exception {
        when(createRestaurantUseCase.createRestaurant(any(Restaurant.class))).thenReturn(savedRestaurant());

        mockMvc.perform(post(RestaurantRouterRest.RESTAURANTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESTAURANT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/restaurants/1"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Restaurante El Sabor"))
                .andExpect(jsonPath("$.address").value("Calle 10 # 5-20"))
                .andExpect(jsonPath("$.nit").value("900123456"))
                .andExpect(jsonPath("$.phone").value("+573005698325"))
                .andExpect(jsonPath("$.logoUrl").value("https://cdn.example.com/logos/el-sabor.png"))
                .andExpect(jsonPath("$.ownerId").value(2));
    }

    @Test
    void shouldSendRequestDataToUseCaseIgnoringIdSentByClient() throws Exception {
        when(createRestaurantUseCase.createRestaurant(any(Restaurant.class))).thenReturn(savedRestaurant());

        mockMvc.perform(post(RestaurantRouterRest.RESTAURANTS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(RESTAURANT_WITH_ID_JSON));

        verify(createRestaurantUseCase).createRestaurant(restaurantCaptor.capture());
        Restaurant sentRestaurant = restaurantCaptor.getValue();
        assertThat(sentRestaurant.getId()).isNull();
        assertThat(sentRestaurant).usingRecursiveComparison().ignoringFields("id").isEqualTo(savedRestaurant());
    }

    @ParameterizedTest
    @MethodSource("errorsAndExpectedResponse")
    void shouldTranslateErrorToProblemDetail(RuntimeException error, int expectedStatus, String expectedDetail)
            throws Exception {
        when(createRestaurantUseCase.createRestaurant(any(Restaurant.class))).thenThrow(error);

        mockMvc.perform(post(RestaurantRouterRest.RESTAURANTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RESTAURANT_JSON))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.detail").value(expectedDetail))
                .andExpect(jsonPath("$.instance").value(RestaurantRouterRest.RESTAURANTS_PATH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{ \"name\": ", "{ \"ownerId\": \"abc\" }", "[]", "null"})
    void shouldReturnBadRequestWhenBodyIsMalformed(String malformedBody) throws Exception {
        mockMvc.perform(post(RestaurantRouterRest.RESTAURANTS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Malformed request body"));

        verifyNoInteractions(createRestaurantUseCase);
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenBodyIsNotJson() throws Exception {
        mockMvc.perform(post(RestaurantRouterRest.RESTAURANTS_PATH)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name=El Sabor"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(createRestaurantUseCase);
    }
}

package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.config.OpenApiConfig;
import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.OrderResponse;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.OrderHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class OrderRouterRest {

    public static final String RESTAURANT_ID_VARIABLE = "restaurantId";
    public static final String RESTAURANT_ORDERS_PATH =
            RestaurantRouterRest.RESTAURANTS_PATH + "/{" + RESTAURANT_ID_VARIABLE + "}/orders";

    private static final String ORDERS_TAG = "Orders";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = RESTAURANT_ORDERS_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createOrder",
                            summary = "Create an order with dishes of one restaurant",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = RESTAURANT_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Restaurant id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CreateOrderRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "201",
                                            description = "Order created with pending status",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "No dishes, invalid quantity, repeated or unavailable dish, "
                                                    + "non-numeric restaurant id or malformed request body",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "401",
                                            description = "Missing, invalid or expired access token",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "403",
                                            description = "The caller is not a client",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The restaurant does not exist",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "The client already has an order in progress",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "500",
                                            description = "Unexpected error",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> orderRoutes(OrderHandler orderHandler,
                                                      GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(RESTAURANT_ORDERS_PATH, orderHandler::createOrder)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

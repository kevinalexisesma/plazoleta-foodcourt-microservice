package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.config.OpenApiConfig;
import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.OrderPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderResponse;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.OrderHandler;
import com.pragma.plazoleta.foodcourt.api.handler.PageQueryReader;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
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
    public static final String ORDERS_PATH = "/api/v1/orders";
    public static final String STATUS_PARAMETER = "status";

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
            ),
            @RouterOperation(
                    path = ORDERS_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listOrders",
                            summary = "List the orders of the employee's restaurant with a status, oldest first",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = {
                                    @Parameter(
                                            name = STATUS_PARAMETER,
                                            in = ParameterIn.QUERY,
                                            required = true,
                                            description = "Status of the orders",
                                            schema = @Schema(implementation = OrderStatus.class)
                                    ),
                                    @Parameter(
                                            name = PageQueryReader.PAGE_PARAMETER,
                                            in = ParameterIn.QUERY,
                                            description = "Page number, starting at 0",
                                            schema = @Schema(
                                                    type = "integer",
                                                    format = "int32",
                                                    defaultValue = "" + PageQueryReader.DEFAULT_PAGE,
                                                    minimum = "" + PageQueryReader.MIN_PAGE,
                                                    maximum = "" + PageQueryReader.MAX_PAGE
                                            )
                                    ),
                                    @Parameter(
                                            name = PageQueryReader.SIZE_PARAMETER,
                                            in = ParameterIn.QUERY,
                                            description = "Orders per page",
                                            schema = @Schema(
                                                    type = "integer",
                                                    format = "int32",
                                                    defaultValue = "" + PageQueryReader.DEFAULT_SIZE,
                                                    minimum = "" + PageQueryReader.MIN_SIZE,
                                                    maximum = "" + PageQueryReader.MAX_SIZE
                                            )
                                    )
                            },
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Page of orders, empty when there are none",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderPageResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing or unknown status, page or size is not a number "
                                                    + "or is out of range",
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
                                            description = "The caller is not an employee "
                                                    + "or does not belong to a restaurant",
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
                .GET(ORDERS_PATH, orderHandler::listOrders)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

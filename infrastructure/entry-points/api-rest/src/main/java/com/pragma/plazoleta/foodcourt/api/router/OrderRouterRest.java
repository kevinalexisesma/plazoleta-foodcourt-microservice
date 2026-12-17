package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.config.OpenApiConfig;
import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DeliverOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.OrderEfficiencyResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderTraceResponse;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.OrderHandler;
import com.pragma.plazoleta.foodcourt.api.handler.PageQueryReader;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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

    public static final String ORDERS_PATH = "/api/v1/orders";
    public static final String STATUS_PARAMETER = "status";
    public static final String RESTAURANT_ID_PARAMETER = "restaurantId";
    public static final String ORDER_ID_VARIABLE = "id";
    public static final String ORDER_ASSIGN_PATH = ORDERS_PATH + "/{" + ORDER_ID_VARIABLE + "}/assign";
    public static final String ORDER_READY_PATH = ORDERS_PATH + "/{" + ORDER_ID_VARIABLE + "}/ready";
    public static final String ORDER_DELIVER_PATH = ORDERS_PATH + "/{" + ORDER_ID_VARIABLE + "}/deliver";
    public static final String ORDER_CANCEL_PATH = ORDERS_PATH + "/{" + ORDER_ID_VARIABLE + "}/cancel";
    public static final String ORDER_TRACES_PATH = ORDERS_PATH + "/{" + ORDER_ID_VARIABLE + "}/traces";
    public static final String ORDER_EFFICIENCY_PATH = ORDERS_PATH + "/efficiency";

    private static final String ORDERS_TAG = "Orders";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = ORDERS_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createOrder",
                            summary = "Create an order with dishes of one restaurant",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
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
                                            description = "Missing restaurant id, no dishes, invalid quantity, "
                                                    + "repeated or unavailable dish or malformed request body",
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
            ),
            @RouterOperation(
                    path = ORDER_ASSIGN_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "assignOrder",
                            summary = "Assign a pending order to the employee and move it to in preparation",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Order assigned to the employee and in preparation",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Non-numeric order id",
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
                                            description = "The caller is not an employee, does not belong to a "
                                                    + "restaurant or the order is from another restaurant",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The order does not exist",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "The order is not pending, for example because "
                                                    + "another employee already took it",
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
                    path = ORDER_READY_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "markOrderReady",
                            summary = "Move an order in preparation to ready and send its pickup PIN to the client "
                                    + "by SMS",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Order ready and client notified; the PIN is not returned",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Non-numeric order id",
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
                                            description = "The caller is not an employee or the order is not "
                                                    + "assigned to them",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The order or its client does not exist",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "The order is not in preparation",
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
                                    ),
                                    @ApiResponse(
                                            responseCode = "503",
                                            description = "The user or messaging service is not available; "
                                                    + "the order stays in preparation",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = ORDER_DELIVER_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "deliverOrder",
                            summary = "Deliver a ready order of the employee's restaurant with the client's PIN",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = DeliverOrderRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Order delivered",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing PIN, PIN that does not match the order, "
                                                    + "non-numeric order id or malformed request body",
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
                                            description = "The caller is not an employee, does not belong to a "
                                                    + "restaurant or the order is from another restaurant",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The order does not exist",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "The order is not ready, for example because it was "
                                                    + "already delivered",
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
                    path = ORDER_CANCEL_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "cancelOrder",
                            summary = "Cancel a pending order of the client",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Order cancelled",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Non-numeric order id",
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
                                            description = "The caller is not a client or the order belongs to "
                                                    + "another client",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The order does not exist",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "The order is not pending, for example because an "
                                                    + "employee already took it or it was already cancelled",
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
                    path = ORDER_TRACES_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listOrderTraces",
                            summary = "List the status changes of an order of the client, oldest first",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = ORDER_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Order id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Status changes of the order in chronological order",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    array = @ArraySchema(
                                                            schema = @Schema(implementation = OrderTraceResponse.class)
                                                    )
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Non-numeric order id",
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
                                            description = "The caller is not a client or the order belongs to "
                                                    + "another client",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The order does not exist",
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
                                    ),
                                    @ApiResponse(
                                            responseCode = "503",
                                            description = "The traceability service is not available",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = ORDER_EFFICIENCY_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "getOrderEfficiency",
                            summary = "Show how long each delivered order of the owner's restaurant took and rank "
                                    + "the employees by their average time",
                            tags = ORDERS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = RESTAURANT_ID_PARAMETER,
                                    in = ParameterIn.QUERY,
                                    required = true,
                                    description = "Restaurant id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Delivered orders from the slowest to the fastest and "
                                                    + "employees from the lowest to the highest average time",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = OrderEfficiencyResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing or non-numeric restaurant id",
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
                                            description = "The caller is not an owner or the restaurant belongs to "
                                                    + "another owner",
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
                                            responseCode = "500",
                                            description = "Unexpected error",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "503",
                                            description = "The traceability service is not available",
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
                .POST(ORDERS_PATH, orderHandler::createOrder)
                .GET(ORDERS_PATH, orderHandler::listOrders)
                .PATCH(ORDER_ASSIGN_PATH, orderHandler::assignOrder)
                .PATCH(ORDER_READY_PATH, orderHandler::markOrderReady)
                .PATCH(ORDER_DELIVER_PATH, orderHandler::deliverOrder)
                .PATCH(ORDER_CANCEL_PATH, orderHandler::cancelOrder)
                .GET(ORDER_TRACES_PATH, orderHandler::listOrderTraces)
                .GET(ORDER_EFFICIENCY_PATH, orderHandler::getOrderEfficiency)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

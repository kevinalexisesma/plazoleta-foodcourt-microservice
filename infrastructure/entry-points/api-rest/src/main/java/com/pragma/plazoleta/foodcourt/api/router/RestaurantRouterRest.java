package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.config.OpenApiConfig;
import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantResponse;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.PageQueryReader;
import com.pragma.plazoleta.foodcourt.api.handler.RestaurantHandler;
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
public class RestaurantRouterRest {

    public static final String RESTAURANT_ID_VARIABLE = "id";
    public static final String RESTAURANTS_PATH = "/api/v1/restaurants";
    public static final String RESTAURANT_BY_ID_PATH = RESTAURANTS_PATH + "/{" + RESTAURANT_ID_VARIABLE + "}";

    private static final String RESTAURANTS_TAG = "Restaurants";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = RESTAURANTS_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createRestaurant",
                            summary = "Create a restaurant for an existing owner",
                            tags = RESTAURANTS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = CreateRestaurantRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "201",
                                            description = "Restaurant created",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = RestaurantResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid restaurant data, owner not found or not an owner, "
                                                    + "or malformed request body",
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
                                            description = "The caller is not an administrator",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "409",
                                            description = "NIT already registered",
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
                                            description = "The user service is not available",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = RESTAURANTS_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listRestaurants",
                            summary = "List the restaurants in alphabetical order",
                            tags = RESTAURANTS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = {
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
                                            description = "Restaurants per page",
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
                                            description = "Page of restaurants, empty when there are none",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = RestaurantPageResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Page or size is not a number or is out of range",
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
                    path = RESTAURANT_BY_ID_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "getRestaurantById",
                            summary = "Get a restaurant by its id",
                            tags = RESTAURANTS_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = RESTAURANT_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Restaurant id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Restaurant found",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = RestaurantResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Restaurant id is not a number",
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
                                            description = "The caller is not a restaurant owner",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "Restaurant not found",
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
    public RouterFunction<ServerResponse> restaurantRoutes(RestaurantHandler restaurantHandler,
                                                           GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(RESTAURANTS_PATH, restaurantHandler::createRestaurant)
                .GET(RESTAURANTS_PATH, restaurantHandler::listRestaurants)
                .GET(RESTAURANT_BY_ID_PATH, restaurantHandler::getRestaurantById)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

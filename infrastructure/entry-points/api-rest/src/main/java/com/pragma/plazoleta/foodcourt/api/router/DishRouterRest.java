package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.config.OpenApiConfig;
import com.pragma.plazoleta.foodcourt.api.dto.ChangeDishStatusRequest;
import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DishPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.DishResponse;
import com.pragma.plazoleta.foodcourt.api.dto.UpdateDishRequest;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.DishHandler;
import com.pragma.plazoleta.foodcourt.api.handler.PageQueryReader;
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
public class DishRouterRest {

    public static final String RESTAURANT_ID_VARIABLE = "restaurantId";
    public static final String RESTAURANT_DISHES_PATH =
            RestaurantRouterRest.RESTAURANTS_PATH + "/{" + RESTAURANT_ID_VARIABLE + "}/dishes";
    public static final String CATEGORY_ID_PARAMETER = "categoryId";
    public static final String DISH_ID_VARIABLE = "id";
    public static final String DISH_BY_ID_PATH = "/api/v1/dishes/{" + DISH_ID_VARIABLE + "}";
    public static final String DISH_STATUS_PATH = DISH_BY_ID_PATH + "/status";

    private static final String DISHES_TAG = "Dishes";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = RESTAURANT_DISHES_PATH,
                    method = RequestMethod.POST,
                    operation = @Operation(
                            operationId = "createDish",
                            summary = "Create a dish in an existing restaurant",
                            tags = DISHES_TAG,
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
                                            schema = @Schema(implementation = CreateDishRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "201",
                                            description = "Dish created and active",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = DishResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid dish data, category not found, "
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
                                            description = "The caller is not the owner of the restaurant",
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
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = RESTAURANT_DISHES_PATH,
                    method = RequestMethod.GET,
                    operation = @Operation(
                            operationId = "listDishes",
                            summary = "List the active dishes of a restaurant in alphabetical order",
                            tags = DISHES_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = {
                                    @Parameter(
                                            name = RESTAURANT_ID_VARIABLE,
                                            in = ParameterIn.PATH,
                                            required = true,
                                            description = "Restaurant id",
                                            schema = @Schema(type = "integer", format = "int64")
                                    ),
                                    @Parameter(
                                            name = CATEGORY_ID_PARAMETER,
                                            in = ParameterIn.QUERY,
                                            description = "Category id, every category when it is not sent",
                                            schema = @Schema(type = "integer", format = "int64")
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
                                            description = "Dishes per page",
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
                                            description = "Page of active dishes, empty when there are none",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = DishPageResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Restaurant id, category id, page or size is not a number, "
                                                    + "or page or size is out of range",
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
                    path = DISH_BY_ID_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "updateDish",
                            summary = "Update the price and/or the description of a dish",
                            tags = DISHES_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = DISH_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Dish id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = UpdateDishRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Dish updated",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = DishResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Invalid price or description, no fields to update, "
                                                    + "non-numeric dish id or malformed request body",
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
                                            description = "The caller is not the owner of the restaurant",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The dish does not exist",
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
                    path = DISH_STATUS_PATH,
                    method = RequestMethod.PATCH,
                    operation = @Operation(
                            operationId = "changeDishStatus",
                            summary = "Enable or disable a dish",
                            tags = DISHES_TAG,
                            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME),
                            parameters = @Parameter(
                                    name = DISH_ID_VARIABLE,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Dish id",
                                    schema = @Schema(type = "integer", format = "int64")
                            ),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ChangeDishStatusRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Dish enabled or disabled",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = DishResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Missing status, non-numeric dish id or malformed request body",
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
                                            description = "The caller is not the owner of the restaurant",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                                    schema = @Schema(implementation = ProblemDetail.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "404",
                                            description = "The dish does not exist",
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
    public RouterFunction<ServerResponse> dishRoutes(DishHandler dishHandler, GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(RESTAURANT_DISHES_PATH, dishHandler::createDish)
                .GET(RESTAURANT_DISHES_PATH, dishHandler::listDishes)
                .PATCH(DISH_BY_ID_PATH, dishHandler::updateDish)
                .PATCH(DISH_STATUS_PATH, dishHandler::changeDishStatus)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

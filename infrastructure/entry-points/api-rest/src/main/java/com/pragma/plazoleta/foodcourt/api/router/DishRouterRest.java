package com.pragma.plazoleta.foodcourt.api.router;

import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DishResponse;
import com.pragma.plazoleta.foodcourt.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.foodcourt.api.handler.DishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    public static final String DISH_BY_ID_PATH = "/api/v1/dishes/{id}";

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
            )
    })
    public RouterFunction<ServerResponse> dishRoutes(DishHandler dishHandler, GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(RESTAURANT_DISHES_PATH, dishHandler::createDish)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}

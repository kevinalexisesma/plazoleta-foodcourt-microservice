package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.mapper.DishRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.DishRouterRest;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.usecase.createdish.CreateDishUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class DishHandler {

    private static final String INVALID_RESTAURANT_ID_MESSAGE = "The restaurant id must be a number";

    private final CreateDishUseCase createDishUseCase;

    public ServerResponse createDish(ServerRequest request) throws ServletException, IOException {
        Long restaurantId = restaurantIdFromPath(request);
        CreateDishRequest createDishRequest = RequestBodyReader.readBody(request, CreateDishRequest.class);
        Dish savedDish = createDishUseCase.createDish(DishRestMapper.toDomain(restaurantId, createDishRequest));

        return ServerResponse.created(dishLocation(savedDish.getId()))
                .body(DishRestMapper.toResponse(savedDish));
    }

    private static Long restaurantIdFromPath(ServerRequest request) {
        String restaurantId = request.pathVariable(DishRouterRest.RESTAURANT_ID_VARIABLE);
        try {
            return Long.valueOf(restaurantId);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_RESTAURANT_ID_MESSAGE, exception);
        }
    }

    private static URI dishLocation(Long dishId) {
        return UriComponentsBuilder.fromPath(DishRouterRest.DISH_BY_ID_PATH)
                .buildAndExpand(dishId)
                .toUri();
    }
}

package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.mapper.RestaurantRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.RestaurantRouterRest;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid.GetRestaurantByIdUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class RestaurantHandler {

    static final String INVALID_RESTAURANT_ID_MESSAGE = "The restaurant id must be a number";

    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    public ServerResponse createRestaurant(ServerRequest request) throws ServletException, IOException {
        CreateRestaurantRequest createRestaurantRequest = RequestBodyReader.readBody(
                request, CreateRestaurantRequest.class);
        Restaurant savedRestaurant = createRestaurantUseCase.createRestaurant(
                RestaurantRestMapper.toDomain(createRestaurantRequest));

        return ServerResponse.created(restaurantLocation(savedRestaurant.getId()))
                .body(RestaurantRestMapper.toResponse(savedRestaurant));
    }

    public ServerResponse getRestaurantById(ServerRequest request) {
        Long restaurantId = PathVariableReader.readId(
                request, RestaurantRouterRest.RESTAURANT_ID_VARIABLE, INVALID_RESTAURANT_ID_MESSAGE);
        Restaurant restaurant = getRestaurantByIdUseCase.getRestaurantById(restaurantId);

        return ServerResponse.ok()
                .body(RestaurantRestMapper.toResponse(restaurant));
    }

    private static URI restaurantLocation(Long restaurantId) {
        return UriComponentsBuilder.fromPath(RestaurantRouterRest.RESTAURANT_BY_ID_PATH)
                .buildAndExpand(restaurantId)
                .toUri();
    }
}

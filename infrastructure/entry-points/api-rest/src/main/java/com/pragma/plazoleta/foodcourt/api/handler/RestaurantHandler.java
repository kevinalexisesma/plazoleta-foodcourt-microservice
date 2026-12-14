package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import com.pragma.plazoleta.foodcourt.api.mapper.RestaurantRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.RestaurantRouterRest;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid.GetRestaurantByIdUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listrestaurants.ListRestaurantsUseCase;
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

    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final GetRestaurantByIdUseCase getRestaurantByIdUseCase;
    private final ListRestaurantsUseCase listRestaurantsUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse createRestaurant(ServerRequest request) throws ServletException, IOException {
        CreateRestaurantRequest createRestaurantRequest = requestBodyReader.readBody(
                request, CreateRestaurantRequest.class);
        Restaurant savedRestaurant = createRestaurantUseCase.createRestaurant(
                RestaurantRestMapper.toDomain(createRestaurantRequest));

        return ServerResponse.created(restaurantLocation(savedRestaurant.getId()))
                .body(RestaurantRestMapper.toResponse(savedRestaurant));
    }

    public ServerResponse getRestaurantById(ServerRequest request) {
        Long restaurantId = PathVariableReader.readId(
                request, RestaurantRouterRest.RESTAURANT_ID_VARIABLE, ApiErrorMessage.INVALID_RESTAURANT_ID);
        Restaurant restaurant = getRestaurantByIdUseCase.getRestaurantById(restaurantId);

        return ServerResponse.ok()
                .body(RestaurantRestMapper.toResponse(restaurant));
    }

    public ServerResponse listRestaurants(ServerRequest request) {
        PageQuery pageQuery = PageQueryReader.readPageQuery(request);
        PageResult<Restaurant> restaurants = listRestaurantsUseCase.listRestaurants(pageQuery);

        return ServerResponse.ok()
                .body(RestaurantRestMapper.toPageResponse(restaurants, pageQuery));
    }

    private static URI restaurantLocation(Long restaurantId) {
        return UriComponentsBuilder.fromPath(RestaurantRouterRest.RESTAURANT_BY_ID_PATH)
                .buildAndExpand(restaurantId)
                .toUri();
    }
}

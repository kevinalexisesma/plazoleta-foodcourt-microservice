package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.mapper.RestaurantRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.RestaurantRouterRest;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.usecase.createrestaurant.CreateRestaurantUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class RestaurantHandler {

    private static final String MISSING_BODY_MESSAGE = "Request body is missing";

    private final CreateRestaurantUseCase createRestaurantUseCase;

    public ServerResponse createRestaurant(ServerRequest request) throws ServletException, IOException {
        CreateRestaurantRequest createRestaurantRequest = readBody(request, CreateRestaurantRequest.class);
        Restaurant savedRestaurant = createRestaurantUseCase.createRestaurant(
                RestaurantRestMapper.toDomain(createRestaurantRequest));

        return ServerResponse.created(restaurantLocation(savedRestaurant.getId()))
                .body(RestaurantRestMapper.toResponse(savedRestaurant));
    }

    private static <T> T readBody(ServerRequest request, Class<T> bodyType) throws ServletException, IOException {
        T body = request.body(bodyType);
        if (body == null) {
            throw new HttpMessageNotReadableException(
                    MISSING_BODY_MESSAGE,
                    new ServletServerHttpRequest(request.servletRequest())
            );
        }
        return body;
    }

    private static URI restaurantLocation(Long restaurantId) {
        return UriComponentsBuilder.fromPath(RestaurantRouterRest.RESTAURANT_BY_ID_PATH)
                .buildAndExpand(restaurantId)
                .toUri();
    }
}

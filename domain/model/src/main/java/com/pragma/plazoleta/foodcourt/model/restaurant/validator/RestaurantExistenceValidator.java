package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;

public final class RestaurantExistenceValidator {

    private RestaurantExistenceValidator() {
    }

    public static Restaurant validateExists(Long restaurantId, RestaurantRepository restaurantRepository) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId)));
    }
}

package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;

public final class RestaurantExistenceValidator {

    private RestaurantExistenceValidator() {
    }

    public static void validateExists(Long restaurantId, RestaurantRepository restaurantRepository) {
        if (restaurantRepository.findById(restaurantId).isEmpty()) {
            throw new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId));
        }
    }
}

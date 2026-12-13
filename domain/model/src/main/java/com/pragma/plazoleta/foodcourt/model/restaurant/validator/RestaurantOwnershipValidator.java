package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;

public final class RestaurantOwnershipValidator {

    private RestaurantOwnershipValidator() {
    }

    public static void validateOwnership(Long restaurantId, Long userId, RestaurantRepository restaurantRepository) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId)));

        if (!restaurant.getOwnerId().equals(userId)) {
            throw new ForbiddenOperationException(
                    ErrorMessage.USER_IS_NOT_RESTAURANT_OWNER.format(userId, restaurantId));
        }
    }
}

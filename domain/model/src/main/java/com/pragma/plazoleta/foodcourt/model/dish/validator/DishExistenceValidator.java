package com.pragma.plazoleta.foodcourt.model.dish.validator;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;

public final class DishExistenceValidator {

    private DishExistenceValidator() {
    }

    public static Dish validateExists(Long dishId, DishRepository dishRepository) {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.DISH_NOT_FOUND.format(dishId)));
    }
}

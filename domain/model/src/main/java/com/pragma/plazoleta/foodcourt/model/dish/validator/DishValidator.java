package com.pragma.plazoleta.foodcourt.model.dish.validator;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;

public final class DishValidator {

    private DishValidator() {
    }

    public static void validate(Dish dish) {
        RequiredFieldValidator.validateRequired("name", dish.getName());
        RequiredFieldValidator.validateRequired("price", dish.getPrice());
        RequiredFieldValidator.validateRequired("description", dish.getDescription());
        RequiredFieldValidator.validateRequired("imageUrl", dish.getImageUrl());
        RequiredFieldValidator.validateRequired("categoryId", dish.getCategoryId());
        RequiredFieldValidator.validateRequired("restaurantId", dish.getRestaurantId());

        validatePrice(dish.getPrice());
    }

    private static void validatePrice(Integer price) {
        if (price <= 0) {
            throw new DomainValidationException(ErrorMessage.PRICE_MUST_BE_POSITIVE.format());
        }
    }
}

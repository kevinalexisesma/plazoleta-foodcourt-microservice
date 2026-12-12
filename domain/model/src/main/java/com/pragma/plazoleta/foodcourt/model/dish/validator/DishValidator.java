package com.pragma.plazoleta.foodcourt.model.dish.validator;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;

public final class DishValidator {

    private static final String DESCRIPTION_FIELD = "description";

    private DishValidator() {
    }

    public static void validate(Dish dish) {
        RequiredFieldValidator.validateRequired("name", dish.getName());
        RequiredFieldValidator.validateRequired("price", dish.getPrice());
        RequiredFieldValidator.validateRequired(DESCRIPTION_FIELD, dish.getDescription());
        RequiredFieldValidator.validateRequired("imageUrl", dish.getImageUrl());
        RequiredFieldValidator.validateRequired("categoryId", dish.getCategoryId());
        RequiredFieldValidator.validateRequired("restaurantId", dish.getRestaurantId());

        validatePrice(dish.getPrice());
    }

    public static void validateUpdate(DishUpdate dishUpdate) {
        if (!dishUpdate.hasPrice() && !dishUpdate.hasDescription()) {
            throw new DomainValidationException(ErrorMessage.NO_FIELDS_TO_UPDATE.format());
        }

        if (dishUpdate.hasPrice()) {
            validatePrice(dishUpdate.price());
        }

        if (dishUpdate.hasDescription()) {
            RequiredFieldValidator.validateRequired(DESCRIPTION_FIELD, dishUpdate.description());
        }
    }

    private static void validatePrice(Integer price) {
        if (price <= 0) {
            throw new DomainValidationException(ErrorMessage.PRICE_MUST_BE_POSITIVE.format());
        }
    }
}

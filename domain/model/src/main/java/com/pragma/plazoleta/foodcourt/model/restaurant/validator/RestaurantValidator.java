package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;

import java.util.regex.Pattern;

public final class RestaurantValidator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?=.{1,13}$)\\+?\\d+$");
    private static final Pattern NIT_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern ONLY_NUMBERS_PATTERN = Pattern.compile("^[\\d\\s]+$");

    private RestaurantValidator() {
    }

    public static void validate(Restaurant restaurant) {
        RequiredFieldValidator.validateRequired("name", restaurant.getName());
        RequiredFieldValidator.validateRequired("address", restaurant.getAddress());
        RequiredFieldValidator.validateRequired("nit", restaurant.getNit());
        RequiredFieldValidator.validateRequired("phone", restaurant.getPhone());
        RequiredFieldValidator.validateRequired("logoUrl", restaurant.getLogoUrl());
        RequiredFieldValidator.validateRequired("ownerId", restaurant.getOwnerId());

        validateNitFormat(restaurant.getNit());
        validatePhoneFormat(restaurant.getPhone());
        validateRestaurantNameFormat(restaurant.getName());
    }

    public static void validateOwnership(Restaurant restaurant, Long userId) {
        if (!restaurant.getOwnerId().equals(userId)) {
            throw new ForbiddenOperationException(
                    ErrorMessage.USER_IS_NOT_RESTAURANT_OWNER.format(userId, restaurant.getId()));
        }
    }

    private static void validateNitFormat(String nit) {
        if (!NIT_PATTERN.matcher(nit).matches()) {
            throw new DomainValidationException(ErrorMessage.NIT_INVALID_FORMAT.format());
        }
    }

    private static void validatePhoneFormat(String phone) {
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new DomainValidationException(ErrorMessage.PHONE_INVALID_FORMAT.format());
        }
    }

    private static void validateRestaurantNameFormat(String name) {
        if (ONLY_NUMBERS_PATTERN.matcher(name).matches()) {
            throw new DomainValidationException(ErrorMessage.RESTAURANT_NAME_ONLY_NUMBERS.format());
        }
    }
}

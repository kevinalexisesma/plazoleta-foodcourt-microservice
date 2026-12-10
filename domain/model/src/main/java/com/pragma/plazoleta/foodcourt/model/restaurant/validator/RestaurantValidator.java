package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

import java.util.regex.Pattern;

public final class RestaurantValidator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?=.{1,13}$)\\+?\\d+$");
    private static final Pattern NIT_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern ONLY_NUMBERS_PATTERN = Pattern.compile("^[\\d\\s]+$");

    private RestaurantValidator() {
    }

    public static void validate(Restaurant restaurant) {
        validateRequired("name", restaurant.getName());
        validateRequired("address", restaurant.getAddress());
        validateRequired("nit", restaurant.getNit());
        validateRequired("phone", restaurant.getPhone());
        validateRequired("logoUrl", restaurant.getLogoUrl());
        validateRequired("ownerId", restaurant.getOwnerId());

        validateNitFormat(restaurant.getNit());
        validatePhoneFormat(restaurant.getPhone());
        validateRestaurantNameFormat(restaurant.getName());
    }

    private static void validateRequired(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }

    private static void validateRequired(String fieldName, Long value) {
        if (value == null) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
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

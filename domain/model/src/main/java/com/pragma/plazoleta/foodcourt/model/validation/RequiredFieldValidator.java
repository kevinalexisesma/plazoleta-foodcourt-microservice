package com.pragma.plazoleta.foodcourt.model.validation;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;

import java.util.Collection;

public final class RequiredFieldValidator {

    private RequiredFieldValidator() {
    }

    public static void validateRequired(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }

    public static void validateRequired(String fieldName, Collection<?> value) {
        if (value == null || value.isEmpty()) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }

    public static void validateRequired(String fieldName, Object value) {
        if (value == null) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }
}

package com.pragma.plazoleta.foodcourt.jpa.helper;

import org.springframework.dao.DataIntegrityViolationException;

public final class ConstraintViolationHelper {

    private ConstraintViolationHelper() {}

    public static boolean isUniqueViolation(DataIntegrityViolationException exception, String constraintName) {
        String detail = exception.getMostSpecificCause().getMessage();
        return detail != null && detail.contains(constraintName);
    }
}

package com.pragma.plazoleta.foodcourt.api.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApiErrorMessage {

    MALFORMED_BODY("Malformed request body"),
    MISSING_BODY("Request body is missing"),
    INVALID_RESTAURANT_ID("The restaurant id must be a number"),
    INVALID_DISH_ID("The dish id must be a number"),
    INVALID_CATEGORY_ID("The category id must be a number"),
    INVALID_ORDER_ID("The order id must be a number"),
    INVALID_PAGE_PARAMETER("The %s must be an integer between %s and %s"),
    INVALID_ORDER_STATUS("The status must be one of: %s"),
    MISSING_USER("The request has no authenticated user"),
    MISSING_RESTAURANT("The authenticated user does not belong to a restaurant"),
    AUTHENTICATION_REQUIRED("A valid access token is required"),
    ACCESS_DENIED("Your role is not allowed to perform this action"),
    UNEXPECTED_ERROR("An unexpected error occurred");

    private final String message;
}

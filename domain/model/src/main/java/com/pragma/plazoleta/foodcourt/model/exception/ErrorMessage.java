package com.pragma.plazoleta.foodcourt.model.exception;

public enum ErrorMessage {

    REQUIRED_FIELD("%s is required"),
    NIT_INVALID_FORMAT("The NIT must consist solely of numbers"),
    NIT_ALREADY_EXISTS("This NIT is already registered"),
    PHONE_INVALID_FORMAT("The phone number must not be longer than 13 characters and must consist only of " +
            "digits and an optional +"),
    RESTAURANT_NAME_ONLY_NUMBERS("The restaurant name cannot consist only of numbers"),
    PRICE_MUST_BE_POSITIVE("The price must be a positive integer greater than 0"),
    QUANTITY_MUST_BE_POSITIVE("The quantity must be a positive integer greater than 0"),
    NO_FIELDS_TO_UPDATE("At least one field must be sent to update"),
    OWNER_NOT_FOUND("User %s does not exist"),
    USER_IS_NOT_OWNER("User %s does not have the owner role"),
    USER_IS_NOT_RESTAURANT_OWNER("User %s is not the owner of restaurant %s"),
    RESTAURANT_NOT_FOUND("Restaurant %s does not exist"),
    CATEGORY_NOT_FOUND("Category %s does not exist"),
    DISH_NOT_FOUND("Dish %s does not exist"),
    DISH_NOT_AVAILABLE("Dish %s is not available in restaurant %s"),
    REPEATED_DISH("Dish %s is repeated in the order"),
    ORDER_IN_PROGRESS("The client already has an order in progress"),
    ORDER_NOT_FOUND("Order %s does not exist"),
    ORDER_NOT_FROM_RESTAURANT("Order %s does not belong to restaurant %s"),
    ORDER_NOT_PENDING("Order %s is not pending"),
    ORDER_NOT_ASSIGNED_TO_EMPLOYEE("Order %s is not assigned to employee %s"),
    ORDER_NOT_IN_PREPARATION("Order %s is not in preparation"),
    ORDER_NOT_READY("Order %s is not ready"),
    PIN_MISMATCH("The PIN does not match order %s"),
    ORDER_NOT_FROM_CLIENT("Order %s does not belong to client %s"),
    ORDER_CANNOT_BE_CANCELLED("Sorry, your order is already in preparation and cannot be cancelled"),
    ORDER_ALREADY_CANCELLED("Your order has already been cancelled"),
    CLIENT_NOT_FOUND("Client %s does not exist"),
    USER_SERVICE_UNAVAILABLE("The user service is not available"),
    MESSAGING_SERVICE_UNAVAILABLE("The messaging service is not available"),
    TRACEABILITY_SERVICE_UNAVAILABLE("The traceability service is not available");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}

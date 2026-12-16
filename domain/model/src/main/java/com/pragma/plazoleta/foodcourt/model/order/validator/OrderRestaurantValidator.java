package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;

public final class OrderRestaurantValidator {

    private OrderRestaurantValidator() {
    }

    public static void validateSameRestaurant(Order order, Long employeeRestaurantId) {
        if (!order.getRestaurantId().equals(employeeRestaurantId)) {
            throw new ForbiddenOperationException(
                    ErrorMessage.ORDER_NOT_FROM_RESTAURANT.format(order.getId(), employeeRestaurantId));
        }
    }
}

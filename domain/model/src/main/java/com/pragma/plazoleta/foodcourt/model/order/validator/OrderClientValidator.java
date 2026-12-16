package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;

public final class OrderClientValidator {

    private OrderClientValidator() {
    }

    public static void validateSameClient(Order order, Long clientId) {
        if (!order.getClientId().equals(clientId)) {
            throw new ForbiddenOperationException(ErrorMessage.ORDER_NOT_FROM_CLIENT.format(order.getId(), clientId));
        }
    }
}

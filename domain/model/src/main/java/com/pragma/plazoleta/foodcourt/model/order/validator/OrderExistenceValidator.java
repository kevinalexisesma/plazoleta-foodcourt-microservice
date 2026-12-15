package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;

public final class OrderExistenceValidator {

    private OrderExistenceValidator() {
    }

    public static Order validateExists(Long orderId, OrderRepository orderRepository) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.ORDER_NOT_FOUND.format(orderId)));
    }
}

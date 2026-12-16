package com.pragma.plazoleta.foodcourt.usecase.deliverorder;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderRestaurantValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeliverOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderTracePublisher orderTracePublisher;

    public Order deliverOrder(Long orderId, String pin, Long employeeId, Long employeeRestaurantId) {
        RequiredFieldValidator.validateRequired("pin", pin);
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        OrderRestaurantValidator.validateSameRestaurant(order, employeeRestaurantId);
        validateReady(order);
        validatePin(order, pin);

        Order deliveredOrder = order.toBuilder()
                .status(OrderStatus.DELIVERED)
                .build();

        Order savedOrder = orderRepository.updateIfStatus(deliveredOrder, OrderStatus.READY)
                .orElseThrow(() -> orderNotReady(orderId));

        orderTracePublisher.publish(OrderTrace.forChange(order, savedOrder, employeeId));
        return savedOrder;
    }

    private static void validateReady(Order order) {
        if (order.getStatus() != OrderStatus.READY) {
            throw orderNotReady(order.getId());
        }
    }

    private static void validatePin(Order order, String pin) {
        if (!pin.equals(order.getPin())) {
            throw new DomainValidationException(ErrorMessage.PIN_MISMATCH.format(order.getId()));
        }
    }

    private static InvalidStatusChangeException orderNotReady(Long orderId) {
        return new InvalidStatusChangeException(ErrorMessage.ORDER_NOT_READY.format(orderId));
    }
}

package com.pragma.plazoleta.foodcourt.usecase.cancelorder;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderClientValidator;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderTracePublisher orderTracePublisher;

    public Order cancelOrder(Long orderId, Long clientId) {
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        OrderClientValidator.validateSameClient(order, clientId);
        validatePending(order);

        Order cancelledOrder = order.toBuilder()
                .status(OrderStatus.CANCELLED)
                .build();

        Order savedOrder = orderRepository.updateIfStatus(cancelledOrder, OrderStatus.PENDING)
                .orElseThrow(() -> orderCannotBeCancelled(currentStatus(orderId)));

        orderTracePublisher.publish(OrderTrace.forChange(order, savedOrder, null));
        return savedOrder;
    }

    private static void validatePending(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw orderCannotBeCancelled(order.getStatus());
        }
    }

    private OrderStatus currentStatus(Long orderId) {
        return OrderExistenceValidator.validateExists(orderId, orderRepository).getStatus();
    }

    private static InvalidStatusChangeException orderCannotBeCancelled(OrderStatus status) {
        ErrorMessage message = status == OrderStatus.CANCELLED
                ? ErrorMessage.ORDER_ALREADY_CANCELLED
                : ErrorMessage.ORDER_CANNOT_BE_CANCELLED;
        return new InvalidStatusChangeException(message.format());
    }
}

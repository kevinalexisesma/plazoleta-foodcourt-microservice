package com.pragma.plazoleta.foodcourt.usecase.assignorder;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderRestaurantValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AssignOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderTracePublisher orderTracePublisher;

    public Order assignOrder(Long orderId, Long employeeId, Long employeeRestaurantId) {
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        OrderRestaurantValidator.validateSameRestaurant(order, employeeRestaurantId);
        validatePending(order);

        Order assignedOrder = order.toBuilder()
                .employeeId(employeeId)
                .status(OrderStatus.IN_PREPARATION)
                .build();

        Order savedOrder = orderRepository.updateIfStatus(assignedOrder, OrderStatus.PENDING)
                .orElseThrow(() -> orderNotPending(orderId));

        orderTracePublisher.publish(OrderTrace.forChange(order, savedOrder, employeeId));
        return savedOrder;
    }

    private static void validatePending(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw orderNotPending(order.getId());
        }
    }

    private static InvalidStatusChangeException orderNotPending(Long orderId) {
        return new InvalidStatusChangeException(ErrorMessage.ORDER_NOT_PENDING.format(orderId));
    }
}

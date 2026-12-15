package com.pragma.plazoleta.foodcourt.usecase.assignorder;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AssignOrderUseCase {

    private final OrderRepository orderRepository;

    public Order assignOrder(Long orderId, Long employeeId, Long employeeRestaurantId) {
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        validateSameRestaurant(order, employeeRestaurantId);
        validatePending(order);

        Order assignedOrder = order.toBuilder()
                .employeeId(employeeId)
                .status(OrderStatus.IN_PREPARATION)
                .build();

        return orderRepository.updateIfStatus(assignedOrder, OrderStatus.PENDING)
                .orElseThrow(() -> orderNotPending(orderId));
    }

    private static void validateSameRestaurant(Order order, Long employeeRestaurantId) {
        if (!order.getRestaurantId().equals(employeeRestaurantId)) {
            throw new ForbiddenOperationException(
                    ErrorMessage.ORDER_NOT_FROM_RESTAURANT.format(order.getId(), employeeRestaurantId));
        }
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

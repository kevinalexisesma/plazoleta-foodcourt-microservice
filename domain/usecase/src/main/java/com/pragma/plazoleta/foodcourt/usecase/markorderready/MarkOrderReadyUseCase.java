package com.pragma.plazoleta.foodcourt.usecase.markorderready;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.notification.NotificationMessage;
import com.pragma.plazoleta.foodcourt.model.notification.gateways.NotificationGateway;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderPinGenerator;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MarkOrderReadyUseCase {

    private final OrderRepository orderRepository;
    private final UserGateway userGateway;
    private final NotificationGateway notificationGateway;
    private final OrderTracePublisher orderTracePublisher;

    public Order markOrderReady(Long orderId, Long employeeId) {
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        validateAssignedEmployee(order, employeeId);
        validateInPreparation(order);
        String clientPhone = findClientPhone(order.getClientId());

        Order readyOrder = order.toBuilder()
                .status(OrderStatus.READY)
                .pin(OrderPinGenerator.generate())
                .build();
        Order savedOrder = orderRepository.updateIfStatus(readyOrder, OrderStatus.IN_PREPARATION)
                .orElseThrow(() -> orderNotInPreparation(orderId));

        notifyClient(savedOrder, clientPhone, order);
        orderTracePublisher.publish(OrderTrace.forChange(order, savedOrder, employeeId));
        return savedOrder;
    }

    private static void validateAssignedEmployee(Order order, Long employeeId) {
        if (!employeeId.equals(order.getEmployeeId())) {
            throw new ForbiddenOperationException(
                    ErrorMessage.ORDER_NOT_ASSIGNED_TO_EMPLOYEE.format(order.getId(), employeeId));
        }
    }

    private static void validateInPreparation(Order order) {
        if (order.getStatus() != OrderStatus.IN_PREPARATION) {
            throw orderNotInPreparation(order.getId());
        }
    }

    private String findClientPhone(Long clientId) {
        return userGateway.findById(clientId)
                .map(User::getCellPhone)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.CLIENT_NOT_FOUND.format(clientId)));
    }

    private void notifyClient(Order readyOrder, String clientPhone, Order previousOrder) {
        String message = NotificationMessage.ORDER_READY.format(readyOrder.getId(), readyOrder.getPin());
        try {
            notificationGateway.sendSms(clientPhone, message);
        } catch (RuntimeException exception) {
            orderRepository.updateIfStatus(previousOrder, OrderStatus.READY);
            throw exception;
        }
    }

    private static InvalidStatusChangeException orderNotInPreparation(Long orderId) {
        return new InvalidStatusChangeException(ErrorMessage.ORDER_NOT_IN_PREPARATION.format(orderId));
    }
}

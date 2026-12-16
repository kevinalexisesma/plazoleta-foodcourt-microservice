package com.pragma.plazoleta.foodcourt.usecase.createorder;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantExistenceValidator;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;
    private final OrderTracePublisher orderTracePublisher;

    public Order createOrder(Order order) {
        OrderValidator.validate(order);
        RestaurantExistenceValidator.validateExists(order.getRestaurantId(), restaurantRepository);
        validateNoOrderInProgress(order.getClientId());
        validateDishesAreAvailable(order);

        Order orderToSave = order.toBuilder()
                .id(null)
                .status(OrderStatus.PENDING)
                .createdAt(Instant.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        Order savedOrder = orderRepository.save(orderToSave);

        orderTracePublisher.publish(OrderTrace.forCreation(savedOrder));
        return savedOrder;
    }

    private void validateNoOrderInProgress(Long clientId) {
        if (orderRepository.existsByClientIdAndStatusIn(clientId, OrderStatus.IN_PROGRESS_STATUSES)) {
            throw new AlreadyExistsException(ErrorMessage.ORDER_IN_PROGRESS.format());
        }
    }

    private void validateDishesAreAvailable(Order order) {
        Long restaurantId = order.getRestaurantId();
        List<Long> dishIds = order.getDishes().stream()
                .map(OrderDish::dishId)
                .toList();
        Set<Long> availableDishIds = dishRepository.findActiveByRestaurantIdAndIds(restaurantId, dishIds).stream()
                .map(Dish::getId)
                .collect(Collectors.toSet());

        for (Long dishId : dishIds) {
            if (!availableDishIds.contains(dishId)) {
                throw new DomainValidationException(ErrorMessage.DISH_NOT_AVAILABLE.format(dishId, restaurantId));
            }
        }
    }
}

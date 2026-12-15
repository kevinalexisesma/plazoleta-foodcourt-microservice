package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class OrderValidator {

    private OrderValidator() {
    }

    public static void validate(Order order) {
        RequiredFieldValidator.validateRequired("clientId", order.getClientId());
        RequiredFieldValidator.validateRequired("restaurantId", order.getRestaurantId());
        RequiredFieldValidator.validateRequired("dishes", order.getDishes());

        order.getDishes().forEach(OrderValidator::validateDish);
        validateNoRepeatedDishes(order.getDishes());
    }

    private static void validateDish(OrderDish dish) {
        RequiredFieldValidator.validateRequired("dishId", dish.dishId());
        RequiredFieldValidator.validateRequired("quantity", dish.quantity());

        if (dish.quantity() <= 0) {
            throw new DomainValidationException(ErrorMessage.QUANTITY_MUST_BE_POSITIVE.format());
        }
    }

    private static void validateNoRepeatedDishes(List<OrderDish> dishes) {
        Set<Long> dishIds = new HashSet<>();
        for (OrderDish dish : dishes) {
            if (!dishIds.add(dish.dishId())) {
                throw new DomainValidationException(ErrorMessage.REPEATED_DISH.format(dish.dishId()));
            }
        }
    }
}

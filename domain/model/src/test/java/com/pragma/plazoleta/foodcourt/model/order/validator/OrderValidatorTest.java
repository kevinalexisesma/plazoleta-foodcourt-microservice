package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderValidatorTest {

    private static Order validOrder() {
        return orderWithDishes(List.of(new OrderDish(1L, 2), new OrderDish(4L, 1)));
    }

    private static Order orderWithDishes(List<OrderDish> dishes) {
        return Order.builder()
                .clientId(20L)
                .restaurantId(1L)
                .dishes(dishes)
                .build();
    }

    private static void assertOrderIsRejected(Order order, String expectedMessage) {
        assertThatThrownBy(() -> OrderValidator.validate(order))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldNotThrowWhenAllFieldsAreValid() {
        assertThatCode(() -> OrderValidator.validate(validOrder()))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenClientIdIsMissing() {
        Order order = validOrder().toBuilder()
                .clientId(null)
                .build();

        assertOrderIsRejected(order, "clientId is required");
    }

    @Test
    void shouldThrowWhenRestaurantIdIsMissing() {
        Order order = validOrder().toBuilder()
                .restaurantId(null)
                .build();

        assertOrderIsRejected(order, "restaurantId is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowWhenThereAreNoDishes(List<OrderDish> dishes) {
        assertOrderIsRejected(orderWithDishes(dishes), "dishes is required");
    }

    @Test
    void shouldThrowWhenDishIdIsMissing() {
        assertOrderIsRejected(orderWithDishes(List.of(new OrderDish(null, 1))), "dishId is required");
    }

    @Test
    void shouldThrowWhenQuantityIsMissing() {
        assertOrderIsRejected(orderWithDishes(List.of(new OrderDish(1L, null))), "quantity is required");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldThrowWhenQuantityIsNotPositive(int quantity) {
        List<OrderDish> dishes = List.of(new OrderDish(1L, 2), new OrderDish(4L, quantity));

        assertOrderIsRejected(orderWithDishes(dishes), "The quantity must be a positive integer greater than 0");
    }

    @Test
    void shouldThrowWhenADishIsRepeated() {
        List<OrderDish> dishes = List.of(new OrderDish(1L, 2), new OrderDish(4L, 1), new OrderDish(1L, 1));

        assertOrderIsRejected(orderWithDishes(dishes), "Dish 1 is repeated in the order");
    }
}

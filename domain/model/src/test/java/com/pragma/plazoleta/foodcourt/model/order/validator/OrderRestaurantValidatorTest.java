package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderRestaurantValidatorTest {

    private static final Order ORDER = Order.builder()
            .id(7L)
            .restaurantId(1L)
            .build();

    @Test
    void shouldNotThrowWhenTheOrderIsFromTheEmployeeRestaurant() {
        assertThatCode(() -> OrderRestaurantValidator.validateSameRestaurant(ORDER, 1L))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowForbiddenWhenTheOrderIsFromAnotherRestaurant() {
        assertThatThrownBy(() -> OrderRestaurantValidator.validateSameRestaurant(ORDER, 2L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to restaurant 2");
    }
}

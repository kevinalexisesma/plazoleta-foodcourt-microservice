package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderClientValidatorTest {

    private static final Order ORDER = Order.builder()
            .id(7L)
            .clientId(10L)
            .build();

    @Test
    void shouldNotThrowWhenTheOrderIsFromTheClient() {
        assertThatCode(() -> OrderClientValidator.validateSameClient(ORDER, 10L))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowForbiddenWhenTheOrderIsFromAnotherClient() {
        assertThatThrownBy(() -> OrderClientValidator.validateSameClient(ORDER, 11L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to client 11");
    }
}

package com.pragma.plazoleta.foodcourt.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidStatusChangeExceptionTest {

    @Test
    void shouldKeepFormattedMessage() {
        InvalidStatusChangeException exception = new InvalidStatusChangeException(
                ErrorMessage.ORDER_NOT_PENDING.format(7L));

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage("Order 7 is not pending");
    }
}

package com.pragma.plazoleta.foodcourt.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotFoundExceptionTest {

    @Test
    void shouldKeepFormattedMessage() {
        NotFoundException exception = new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(7L));

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage("Restaurant 7 does not exist");
    }
}

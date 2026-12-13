package com.pragma.plazoleta.foodcourt.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ForbiddenOperationExceptionTest {

    @Test
    void shouldKeepFormattedMessage() {
        ForbiddenOperationException exception = new ForbiddenOperationException(
                ErrorMessage.USER_IS_NOT_RESTAURANT_OWNER.format(5L, 1L));

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage("User 5 is not the owner of restaurant 1");
    }
}

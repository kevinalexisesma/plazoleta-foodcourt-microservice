package com.pragma.plazoleta.foodcourt.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AlreadyExistsExceptionTest {

    @Test
    void shouldKeepMessage() {
        AlreadyExistsException exception = new AlreadyExistsException(ErrorMessage.NIT_ALREADY_EXISTS.format());

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage("This NIT is already registered")
                .hasNoCause();
    }

    @Test
    void shouldKeepMessageAndOriginalCause() {
        IllegalStateException cause = new IllegalStateException("Duplicate entry");

        AlreadyExistsException exception = new AlreadyExistsException(
                ErrorMessage.NIT_ALREADY_EXISTS.format(), cause);

        assertThat(exception)
                .hasMessage("This NIT is already registered")
                .hasCause(cause);
    }
}

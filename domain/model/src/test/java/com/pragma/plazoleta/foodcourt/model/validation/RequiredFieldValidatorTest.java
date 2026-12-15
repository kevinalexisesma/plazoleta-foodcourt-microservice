package com.pragma.plazoleta.foodcourt.model.validation;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequiredFieldValidatorTest {

    private static final String BLANK = "   ";

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenTextIsMissing(String value) {
        assertThatThrownBy(() -> RequiredFieldValidator.validateRequired("name", value))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("name is required");
    }

    @Test
    void shouldNotThrowWhenTextHasContent() {
        assertThatCode(() -> RequiredFieldValidator.validateRequired("name", "Hamburguesa"))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowWhenCollectionIsMissing(List<Long> value) {
        assertThatThrownBy(() -> RequiredFieldValidator.validateRequired("dishes", value))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("dishes is required");
    }

    @Test
    void shouldNotThrowWhenCollectionHasElements() {
        assertThatCode(() -> RequiredFieldValidator.validateRequired("dishes", List.of(1L)))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenValueIsNull() {
        Long categoryId = null;

        assertThatThrownBy(() -> RequiredFieldValidator.validateRequired("categoryId", categoryId))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("categoryId is required");
    }

    @Test
    void shouldNotThrowWhenValueIsPresent() {
        assertThatCode(() -> RequiredFieldValidator.validateRequired("categoryId", 1L))
                .doesNotThrowAnyException();
    }
}

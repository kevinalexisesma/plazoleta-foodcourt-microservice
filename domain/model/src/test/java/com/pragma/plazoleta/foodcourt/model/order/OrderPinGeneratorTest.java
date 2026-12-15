package com.pragma.plazoleta.foodcourt.model.order;

import org.junit.jupiter.api.RepeatedTest;

import static org.assertj.core.api.Assertions.assertThat;

class OrderPinGeneratorTest {

    @RepeatedTest(50)
    void shouldGenerateASixDigitPin() {
        String pin = OrderPinGenerator.generate();

        assertThat(pin).matches("\\d{6}");
    }
}

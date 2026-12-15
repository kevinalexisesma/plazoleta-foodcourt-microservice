package com.pragma.plazoleta.foodcourt.model.notification;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMessageTest {

    @Test
    void shouldFillTheOrderAndThePinInTheReadyMessage() {
        String message = NotificationMessage.ORDER_READY.format(7L, "048213");

        assertThat(message).isEqualTo("Your order 7 is ready. Your pickup PIN is 048213");
    }
}

package com.pragma.plazoleta.foodcourt.consumer.messaging;

public record SmsRequest(
        String phoneNumber,
        String message
) {
}

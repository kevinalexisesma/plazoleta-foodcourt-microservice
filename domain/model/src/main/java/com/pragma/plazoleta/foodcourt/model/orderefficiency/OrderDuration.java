package com.pragma.plazoleta.foodcourt.model.orderefficiency;

import java.time.Duration;
import java.time.Instant;

public record OrderDuration(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        Duration duration
) {
}

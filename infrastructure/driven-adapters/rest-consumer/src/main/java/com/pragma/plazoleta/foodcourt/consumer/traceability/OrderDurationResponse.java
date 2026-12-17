package com.pragma.plazoleta.foodcourt.consumer.traceability;

import java.time.Instant;

public record OrderDurationResponse(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        long durationSeconds
) {
}

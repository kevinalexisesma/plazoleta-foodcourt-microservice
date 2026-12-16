package com.pragma.plazoleta.foodcourt.consumer.traceability;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;

import java.time.Instant;

public record OrderTraceResponse(
        Long orderId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long employeeId,
        Instant changedAt
) {
}

package com.pragma.plazoleta.foodcourt.sqs.sender;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;

import java.time.Instant;

public record OrderTraceMessage(
        Long orderId,
        Long restaurantId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long employeeId,
        Instant changedAt
) {
}

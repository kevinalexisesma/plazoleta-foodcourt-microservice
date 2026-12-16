package com.pragma.plazoleta.foodcourt.api.dto;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;

import java.time.Instant;

public record OrderTraceResponse(
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long employeeId,
        Instant changedAt
) {
}

package com.pragma.plazoleta.foodcourt.api.dto;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long clientId,
        Long restaurantId,
        Long employeeId,
        OrderStatus status,
        Instant createdAt,
        List<OrderDishResponse> dishes
) {
}

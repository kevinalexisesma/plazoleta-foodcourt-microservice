package com.pragma.plazoleta.foodcourt.api.dto;

public record OrderDishResponse(
        Long dishId,
        Integer quantity
) {
}

package com.pragma.plazoleta.foodcourt.api.dto;

public record OrderDishRequest(
        Long dishId,
        Integer quantity
) {
}

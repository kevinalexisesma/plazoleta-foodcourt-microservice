package com.pragma.plazoleta.foodcourt.api.dto;

public record UpdateDishRequest(
        Integer price,
        String description
) {
}

package com.pragma.plazoleta.foodcourt.api.dto;

public record CreateDishRequest(
        String name,
        Integer price,
        String description,
        String imageUrl,
        Long categoryId
) {
}

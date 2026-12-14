package com.pragma.plazoleta.foodcourt.api.dto;

public record MenuDishResponse(
        Long id,
        String name,
        Integer price,
        String description,
        String imageUrl,
        Long categoryId
) {
}

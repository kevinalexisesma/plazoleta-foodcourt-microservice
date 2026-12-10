package com.pragma.plazoleta.foodcourt.api.dto;

public record DishResponse(
        Long id,
        String name,
        Integer price,
        String description,
        String imageUrl,
        Long categoryId,
        Long restaurantId,
        Boolean active
) {
}

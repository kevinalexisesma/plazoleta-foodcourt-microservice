package com.pragma.plazoleta.foodcourt.api.dto;

import jakarta.validation.constraints.Size;

public record CreateDishRequest(
        @Size(max = FieldLength.NAME) String name,
        Integer price,
        @Size(max = FieldLength.DESCRIPTION) String description,
        @Size(max = FieldLength.URL) String imageUrl,
        Long categoryId,
        Long restaurantId
) {
}

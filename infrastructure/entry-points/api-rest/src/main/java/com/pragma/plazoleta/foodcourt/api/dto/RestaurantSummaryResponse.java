package com.pragma.plazoleta.foodcourt.api.dto;

public record RestaurantSummaryResponse(
        Long id,
        String name,
        String logoUrl
) {
}

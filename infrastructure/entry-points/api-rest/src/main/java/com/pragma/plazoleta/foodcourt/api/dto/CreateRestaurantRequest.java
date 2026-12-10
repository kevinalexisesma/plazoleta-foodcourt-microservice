package com.pragma.plazoleta.foodcourt.api.dto;

public record CreateRestaurantRequest(
        String name,
        String address,
        String nit,
        String phone,
        String logoUrl,
        Long ownerId
) {
}

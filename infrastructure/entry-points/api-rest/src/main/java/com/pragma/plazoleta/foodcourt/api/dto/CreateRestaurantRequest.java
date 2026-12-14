package com.pragma.plazoleta.foodcourt.api.dto;

import jakarta.validation.constraints.Size;

public record CreateRestaurantRequest(
        @Size(max = FieldLength.NAME) String name,
        @Size(max = FieldLength.ADDRESS) String address,
        @Size(max = FieldLength.NIT) String nit,
        String phone,
        @Size(max = FieldLength.URL) String logoUrl,
        Long ownerId
) {
}

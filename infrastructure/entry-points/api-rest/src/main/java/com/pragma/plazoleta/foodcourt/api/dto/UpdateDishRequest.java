package com.pragma.plazoleta.foodcourt.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateDishRequest(
        Integer price,
        @Size(max = FieldLength.DESCRIPTION) String description
) {
}

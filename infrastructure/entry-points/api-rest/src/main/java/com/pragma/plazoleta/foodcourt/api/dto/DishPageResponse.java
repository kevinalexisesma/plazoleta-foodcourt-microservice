package com.pragma.plazoleta.foodcourt.api.dto;

import java.util.List;

public record DishPageResponse(
        List<MenuDishResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}

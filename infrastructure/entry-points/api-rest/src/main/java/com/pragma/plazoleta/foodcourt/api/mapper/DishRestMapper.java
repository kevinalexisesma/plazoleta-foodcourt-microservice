package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DishResponse;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;

public final class DishRestMapper {

    private DishRestMapper() {}

    public static Dish toDomain(Long restaurantId, CreateDishRequest request) {
        return Dish.builder()
                .name(request.name())
                .price(request.price())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .categoryId(request.categoryId())
                .restaurantId(restaurantId)
                .build();
    }

    public static DishResponse toResponse(Dish dish) {
        return new DishResponse(
                dish.getId(),
                dish.getName(),
                dish.getPrice(),
                dish.getDescription(),
                dish.getImageUrl(),
                dish.getCategoryId(),
                dish.getRestaurantId(),
                dish.getActive()
        );
    }
}

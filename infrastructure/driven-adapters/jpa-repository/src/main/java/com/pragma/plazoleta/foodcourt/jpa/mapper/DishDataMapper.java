package com.pragma.plazoleta.foodcourt.jpa.mapper;

import com.pragma.plazoleta.foodcourt.jpa.dish.DishData;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;

public final class DishDataMapper {

    private DishDataMapper() {}

    public static DishData toData(Dish dish) {
        return DishData.builder()
                .id(dish.getId())
                .name(dish.getName())
                .categoryId(dish.getCategoryId())
                .description(dish.getDescription())
                .price(dish.getPrice())
                .restaurantId(dish.getRestaurantId())
                .imageUrl(dish.getImageUrl())
                .active(dish.getActive())
                .build();
    }

    public static Dish toDomain(DishData dishData) {
        return Dish.builder()
                .id(dishData.getId())
                .name(dishData.getName())
                .price(dishData.getPrice())
                .description(dishData.getDescription())
                .imageUrl(dishData.getImageUrl())
                .categoryId(dishData.getCategoryId())
                .restaurantId(dishData.getRestaurantId())
                .active(dishData.getActive())
                .build();
    }
}

package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.CreateDishRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DishPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.DishResponse;
import com.pragma.plazoleta.foodcourt.api.dto.MenuDishResponse;
import com.pragma.plazoleta.foodcourt.api.dto.UpdateDishRequest;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;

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

    public static DishUpdate toDomain(UpdateDishRequest request) {
        return new DishUpdate(request.price(), request.description());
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

    public static DishPageResponse toPageResponse(PageResult<Dish> dishes, PageQuery pageQuery) {
        return new DishPageResponse(
                dishes.content().stream()
                        .map(DishRestMapper::toMenuResponse)
                        .toList(),
                pageQuery.page(),
                pageQuery.size(),
                dishes.totalElements(),
                dishes.totalPages()
        );
    }

    private static MenuDishResponse toMenuResponse(Dish dish) {
        return new MenuDishResponse(
                dish.getId(),
                dish.getName(),
                dish.getPrice(),
                dish.getDescription(),
                dish.getImageUrl(),
                dish.getCategoryId()
        );
    }
}

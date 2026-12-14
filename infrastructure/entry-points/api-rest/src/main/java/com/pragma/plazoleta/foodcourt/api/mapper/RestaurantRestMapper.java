package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantResponse;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantSummaryResponse;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

public final class RestaurantRestMapper {

    private RestaurantRestMapper() {}

    public static Restaurant toDomain(CreateRestaurantRequest request) {
        return Restaurant.builder()
                .name(request.name())
                .address(request.address())
                .nit(request.nit())
                .phone(request.phone())
                .logoUrl(request.logoUrl())
                .ownerId(request.ownerId())
                .build();
    }

    public static RestaurantResponse toResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getNit(),
                restaurant.getPhone(),
                restaurant.getLogoUrl(),
                restaurant.getOwnerId()
        );
    }

    public static RestaurantPageResponse toPageResponse(PageResult<Restaurant> restaurants, PageQuery pageQuery) {
        return new RestaurantPageResponse(
                restaurants.content().stream()
                        .map(RestaurantRestMapper::toSummaryResponse)
                        .toList(),
                pageQuery.page(),
                pageQuery.size(),
                restaurants.totalElements(),
                restaurants.totalPages()
        );
    }

    private static RestaurantSummaryResponse toSummaryResponse(Restaurant restaurant) {
        return new RestaurantSummaryResponse(restaurant.getId(), restaurant.getName(), restaurant.getLogoUrl());
    }
}

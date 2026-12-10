package com.pragma.plazoleta.foodcourt.jpa.mapper;

import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantData;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

public final class RestaurantDataMapper {

    private RestaurantDataMapper() {}

    public static RestaurantData toData(Restaurant restaurant) {
        return RestaurantData.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .nit(restaurant.getNit())
                .phone(restaurant.getPhone())
                .logoUrl(restaurant.getLogoUrl())
                .ownerId(restaurant.getOwnerId())
                .build();
    }

    public static Restaurant toDomain(RestaurantData restaurantData) {
        return Restaurant.builder()
                .id(restaurantData.getId())
                .name(restaurantData.getName())
                .address(restaurantData.getAddress())
                .nit(restaurantData.getNit())
                .phone(restaurantData.getPhone())
                .logoUrl(restaurantData.getLogoUrl())
                .ownerId(restaurantData.getOwnerId())
                .build();
    }
}

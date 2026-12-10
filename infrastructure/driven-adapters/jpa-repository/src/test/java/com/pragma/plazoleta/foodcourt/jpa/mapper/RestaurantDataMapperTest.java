package com.pragma.plazoleta.foodcourt.jpa.mapper;

import com.pragma.plazoleta.foodcourt.jpa.restaurant.RestaurantData;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RestaurantDataMapperTest {

    @Test
    void shouldMapEveryFieldFromRestaurantToData() {
        Restaurant restaurant = Restaurant.builder()
                .id(1L)
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit("900123456")
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();

        RestaurantData restaurantData = RestaurantDataMapper.toData(restaurant);

        assertThat(restaurantData).usingRecursiveComparison().isEqualTo(restaurant);
    }

    @Test
    void shouldMapEveryFieldFromDataToRestaurant() {
        RestaurantData restaurantData = RestaurantData.builder()
                .id(1L)
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit("900123456")
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();

        Restaurant restaurant = RestaurantDataMapper.toDomain(restaurantData);

        assertThat(restaurant).usingRecursiveComparison().isEqualTo(restaurantData);
    }
}

package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.foodcourt.api.dto.RestaurantResponse;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RestaurantRestMapperTest {

    @Test
    void shouldMapEveryRequestFieldToRestaurantWithoutId() {
        CreateRestaurantRequest request = new CreateRestaurantRequest(
                "Restaurante El Sabor",
                "Calle 10 # 5-20",
                "900123456",
                "+573005698325",
                "https://cdn.example.com/logos/el-sabor.png",
                2L
        );

        Restaurant restaurant = RestaurantRestMapper.toDomain(request);

        assertThat(restaurant.getId()).isNull();
        assertThat(restaurant).usingRecursiveComparison().ignoringFields("id").isEqualTo(request);
    }

    @Test
    void shouldMapEveryRestaurantFieldToResponse() {
        Restaurant restaurant = Restaurant.builder()
                .id(1L)
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit("900123456")
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();

        RestaurantResponse response = RestaurantRestMapper.toResponse(restaurant);

        assertThat(response).usingRecursiveComparison().isEqualTo(restaurant);
    }
}

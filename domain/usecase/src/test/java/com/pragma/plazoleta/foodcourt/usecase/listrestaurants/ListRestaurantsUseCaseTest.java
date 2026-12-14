package com.pragma.plazoleta.foodcourt.usecase.listrestaurants;

import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListRestaurantsUseCaseTest {

    private static final PageQuery PAGE_QUERY = new PageQuery(1, 5);

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ListRestaurantsUseCase listRestaurantsUseCase;

    @Test
    void shouldReturnThePageFoundByRepository() {
        Restaurant storedRestaurant = Restaurant.builder()
                .id(1L)
                .name("El Sabor")
                .build();
        PageResult<Restaurant> storedPage = new PageResult<>(List.of(storedRestaurant), 6, 2);
        when(restaurantRepository.findAll(PAGE_QUERY)).thenReturn(storedPage);

        PageResult<Restaurant> result = listRestaurantsUseCase.listRestaurants(PAGE_QUERY);

        assertThat(result).isEqualTo(storedPage);
    }

    @Test
    void shouldReturnAnEmptyPageWhenThereAreNoRestaurants() {
        when(restaurantRepository.findAll(PAGE_QUERY)).thenReturn(new PageResult<>(List.of(), 0, 0));

        PageResult<Restaurant> result = listRestaurantsUseCase.listRestaurants(PAGE_QUERY);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
    }
}

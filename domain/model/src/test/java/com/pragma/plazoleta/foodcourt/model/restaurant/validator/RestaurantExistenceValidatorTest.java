package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantExistenceValidatorTest {

    private static final Long RESTAURANT_ID = 10L;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Test
    void shouldReturnTheRestaurantWhenItExists() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));

        Restaurant result = RestaurantExistenceValidator.validateExists(RESTAURANT_ID, restaurantRepository);

        assertThat(result).isSameAs(restaurant);
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> RestaurantExistenceValidator.validateExists(RESTAURANT_ID, restaurantRepository))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 10 does not exist");
    }
}

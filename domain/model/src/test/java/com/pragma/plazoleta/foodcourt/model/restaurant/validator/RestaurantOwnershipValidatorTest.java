package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantOwnershipValidatorTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;

    @Mock
    private RestaurantRepository restaurantRepository;

    private void givenRestaurantExists() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(OWNER_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    @Test
    void shouldNotThrowWhenUserIsTheRestaurantOwner() {
        givenRestaurantExists();

        assertThatCode(() -> RestaurantOwnershipValidator.validateOwnership(
                RESTAURANT_ID, OWNER_ID, restaurantRepository))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowForbiddenWhenUserIsNotTheRestaurantOwner() {
        givenRestaurantExists();

        assertThatThrownBy(() -> RestaurantOwnershipValidator.validateOwnership(
                RESTAURANT_ID, 2L, restaurantRepository))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 2 is not the owner of restaurant 10");
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> RestaurantOwnershipValidator.validateOwnership(
                RESTAURANT_ID, OWNER_ID, restaurantRepository))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 10 does not exist");
    }
}

package com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid;

import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetRestaurantByIdUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private GetRestaurantByIdUseCase getRestaurantByIdUseCase;

    @Test
    void shouldReturnRestaurantFoundByRepository() {
        Restaurant storedRestaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(2L)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(storedRestaurant));

        Restaurant result = getRestaurantByIdUseCase.getRestaurantById(RESTAURANT_ID);

        assertThat(result).isSameAs(storedRestaurant);
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getRestaurantByIdUseCase.getRestaurantById(RESTAURANT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 1 does not exist");
    }
}

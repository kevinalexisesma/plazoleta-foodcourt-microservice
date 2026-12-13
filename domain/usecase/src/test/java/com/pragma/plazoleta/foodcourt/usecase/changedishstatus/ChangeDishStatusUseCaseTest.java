package com.pragma.plazoleta.foodcourt.usecase.changedishstatus;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChangeDishStatusUseCaseTest {

    private static final Long DISH_ID = 10L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OWNER_ID = 2L;

    @Mock
    private DishRepository dishRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ChangeDishStatusUseCase changeDishStatusUseCase;

    @Captor
    private ArgumentCaptor<Dish> dishCaptor;

    private static Dish storedDish(boolean active) {
        return Dish.builder()
                .id(DISH_ID)
                .name("Hamburguesa clásica")
                .price(25000)
                .description("Carne de res, queso cheddar y papas a la francesa")
                .imageUrl("https://cdn.example.com/dishes/hamburguesa.png")
                .categoryId(3L)
                .restaurantId(RESTAURANT_ID)
                .active(active)
                .build();
    }

    private void givenDishOfOwnedRestaurantExists(boolean active) {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(OWNER_ID)
                .build();
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.of(storedDish(active)));
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    @Test
    void shouldReturnDishSavedByRepository() {
        Dish savedDish = storedDish(false);
        givenDishOfOwnedRestaurantExists(true);
        when(dishRepository.save(any(Dish.class))).thenReturn(savedDish);

        Dish result = changeDishStatusUseCase.changeDishStatus(DISH_ID, false, OWNER_ID);

        assertThat(result).isSameAs(savedDish);
    }

    @ParameterizedTest
    @CsvSource({"true, false", "false, true", "false, false", "true, true"})
    void shouldSaveDishChangingOnlyItsStatus(boolean currentStatus, boolean requestedStatus) {
        givenDishOfOwnedRestaurantExists(currentStatus);

        changeDishStatusUseCase.changeDishStatus(DISH_ID, requestedStatus, OWNER_ID);

        verify(dishRepository).save(dishCaptor.capture());
        assertThat(dishCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(storedDish(requestedStatus));
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenStatusIsMissing() {
        assertThatThrownBy(() -> changeDishStatusUseCase.changeDishStatus(DISH_ID, null, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("active is required");

        verifyNoInteractions(dishRepository, restaurantRepository);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenDishDoesNotExist() {
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> changeDishStatusUseCase.changeDishStatus(DISH_ID, false, OWNER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Dish 10 does not exist");

        verify(dishRepository, never()).save(any(Dish.class));
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void shouldThrowForbiddenAndNotSaveWhenUserIsNotTheRestaurantOwner() {
        givenDishOfOwnedRestaurantExists(true);

        assertThatThrownBy(() -> changeDishStatusUseCase.changeDishStatus(DISH_ID, false, 5L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 5 is not the owner of restaurant 1");

        verify(dishRepository, never()).save(any(Dish.class));
    }
}

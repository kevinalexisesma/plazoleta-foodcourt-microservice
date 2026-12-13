package com.pragma.plazoleta.foodcourt.usecase.updatedish;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class UpdateDishUseCaseTest {

    private static final Long DISH_ID = 10L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OWNER_ID = 2L;
    private static final Integer NEW_PRICE = 30000;
    private static final String NEW_DESCRIPTION = "Con doble carne y queso azul";

    @Mock
    private DishRepository dishRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private UpdateDishUseCase updateDishUseCase;

    @Captor
    private ArgumentCaptor<Dish> dishCaptor;

    private static Dish storedDish() {
        return Dish.builder()
                .id(DISH_ID)
                .name("Hamburguesa clásica")
                .price(25000)
                .description("Carne de res, queso cheddar y papas a la francesa")
                .imageUrl("https://cdn.example.com/dishes/hamburguesa.png")
                .categoryId(3L)
                .restaurantId(RESTAURANT_ID)
                .active(false)
                .build();
    }

    private void givenDishExists() {
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.of(storedDish()));
    }

    private void givenRestaurantExists() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(OWNER_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private void givenDishOfOwnedRestaurantExists() {
        givenDishExists();
        givenRestaurantExists();
    }

    private void assertSavedDishIs(Dish expectedDish) {
        verify(dishRepository).save(dishCaptor.capture());
        assertThat(dishCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(expectedDish);
    }

    @Test
    void shouldReturnDishSavedByRepository() {
        Dish savedDish = storedDish();
        givenDishOfOwnedRestaurantExists();
        when(dishRepository.save(any(Dish.class))).thenReturn(savedDish);

        Dish result = updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, NEW_DESCRIPTION), OWNER_ID);

        assertThat(result).isSameAs(savedDish);
    }

    @Test
    void shouldChangeOnlyPriceAndDescription() {
        givenDishOfOwnedRestaurantExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, NEW_DESCRIPTION), OWNER_ID);

        assertSavedDishIs(storedDish().toBuilder()
                .price(NEW_PRICE)
                .description(NEW_DESCRIPTION)
                .build());
    }

    @Test
    void shouldKeepDescriptionWhenOnlyPriceIsSent() {
        givenDishOfOwnedRestaurantExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, null), OWNER_ID);

        assertSavedDishIs(storedDish().toBuilder()
                .price(NEW_PRICE)
                .build());
    }

    @Test
    void shouldKeepPriceWhenOnlyDescriptionIsSent() {
        givenDishOfOwnedRestaurantExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(null, NEW_DESCRIPTION), OWNER_ID);

        assertSavedDishIs(storedDish().toBuilder()
                .description(NEW_DESCRIPTION)
                .build());
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenUpdateIsInvalid() {
        DishUpdate updateWithoutFields = new DishUpdate(null, null);

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, updateWithoutFields, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("At least one field must be sent to update");

        verifyNoInteractions(dishRepository, restaurantRepository);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenDishDoesNotExist() {
        DishUpdate dishUpdate = new DishUpdate(NEW_PRICE, NEW_DESCRIPTION);
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, dishUpdate, OWNER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Dish 10 does not exist");

        verify(dishRepository, never()).save(any(Dish.class));
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenRestaurantOfTheDishDoesNotExist() {
        DishUpdate dishUpdate = new DishUpdate(NEW_PRICE, NEW_DESCRIPTION);
        givenDishExists();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, dishUpdate, OWNER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 1 does not exist");

        verify(dishRepository, never()).save(any(Dish.class));
    }

    @Test
    void shouldThrowForbiddenAndNotSaveWhenUserIsNotTheRestaurantOwner() {
        DishUpdate dishUpdate = new DishUpdate(NEW_PRICE, NEW_DESCRIPTION);
        givenDishOfOwnedRestaurantExists();

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, dishUpdate, 5L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 5 is not the owner of restaurant 1");

        verify(dishRepository, never()).save(any(Dish.class));
    }
}

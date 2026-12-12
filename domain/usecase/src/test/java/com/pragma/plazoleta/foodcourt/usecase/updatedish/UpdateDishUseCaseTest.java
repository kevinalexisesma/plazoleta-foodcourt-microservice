package com.pragma.plazoleta.foodcourt.usecase.updatedish;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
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
    private static final Integer NEW_PRICE = 30000;
    private static final String NEW_DESCRIPTION = "Con doble carne y queso azul";

    @Mock
    private DishRepository dishRepository;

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
                .restaurantId(1L)
                .active(false)
                .build();
    }

    private void givenDishExists() {
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.of(storedDish()));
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
        givenDishExists();
        when(dishRepository.save(any(Dish.class))).thenReturn(savedDish);

        Dish result = updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, NEW_DESCRIPTION));

        assertThat(result).isSameAs(savedDish);
    }

    @Test
    void shouldChangeOnlyPriceAndDescription() {
        givenDishExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, NEW_DESCRIPTION));

        assertSavedDishIs(storedDish().toBuilder()
                .price(NEW_PRICE)
                .description(NEW_DESCRIPTION)
                .build());
    }

    @Test
    void shouldKeepDescriptionWhenOnlyPriceIsSent() {
        givenDishExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(NEW_PRICE, null));

        assertSavedDishIs(storedDish().toBuilder()
                .price(NEW_PRICE)
                .build());
    }

    @Test
    void shouldKeepPriceWhenOnlyDescriptionIsSent() {
        givenDishExists();

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(null, NEW_DESCRIPTION));

        assertSavedDishIs(storedDish().toBuilder()
                .description(NEW_DESCRIPTION)
                .build());
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenUpdateIsInvalid() {
        DishUpdate updateWithoutFields = new DishUpdate(null, null);

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, updateWithoutFields))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("At least one field must be sent to update");

        verifyNoInteractions(dishRepository);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenDishDoesNotExist() {
        DishUpdate dishUpdate = new DishUpdate(NEW_PRICE, NEW_DESCRIPTION);
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateDishUseCase.updateDish(DISH_ID, dishUpdate))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Dish 10 does not exist");

        verify(dishRepository, never()).save(any(Dish.class));
    }
}

package com.pragma.plazoleta.foodcourt.model.dish.validator;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishExistenceValidatorTest {

    private static final Long DISH_ID = 10L;

    @Mock
    private DishRepository dishRepository;

    @Test
    void shouldReturnTheDishWhenItExists() {
        Dish dish = Dish.builder()
                .id(DISH_ID)
                .build();
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.of(dish));

        Dish result = DishExistenceValidator.validateExists(DISH_ID, dishRepository);

        assertThat(result).isSameAs(dish);
    }

    @Test
    void shouldThrowNotFoundWhenDishDoesNotExist() {
        when(dishRepository.findById(DISH_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> DishExistenceValidator.validateExists(DISH_ID, dishRepository))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Dish 10 does not exist");
    }
}

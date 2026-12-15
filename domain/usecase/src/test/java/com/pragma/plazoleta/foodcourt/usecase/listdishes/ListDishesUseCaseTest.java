package com.pragma.plazoleta.foodcourt.usecase.listdishes;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListDishesUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long CATEGORY_ID = 2L;
    private static final PageQuery PAGE_QUERY = new PageQuery(1, 5);

    @Mock
    private DishRepository dishRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ListDishesUseCase listDishesUseCase;

    @Test
    void shouldReturnTheDishesOfTheCategory() {
        PageResult<Dish> storedPage = pageWithOneDish();
        givenAnExistingRestaurant();
        when(dishRepository.findActiveByRestaurantId(RESTAURANT_ID, CATEGORY_ID, PAGE_QUERY)).thenReturn(storedPage);

        PageResult<Dish> result = listDishesUseCase.listDishes(RESTAURANT_ID, CATEGORY_ID, PAGE_QUERY);

        assertThat(result).isEqualTo(storedPage);
    }

    @Test
    void shouldReturnTheDishesOfEveryCategoryWhenThereIsNoFilter() {
        PageResult<Dish> storedPage = pageWithOneDish();
        givenAnExistingRestaurant();
        when(dishRepository.findActiveByRestaurantId(RESTAURANT_ID, null, PAGE_QUERY)).thenReturn(storedPage);

        PageResult<Dish> result = listDishesUseCase.listDishes(RESTAURANT_ID, null, PAGE_QUERY);

        assertThat(result).isEqualTo(storedPage);
    }

    @Test
    void shouldRejectAMissingRestaurantId() {
        assertThatThrownBy(() -> listDishesUseCase.listDishes(null, CATEGORY_ID, PAGE_QUERY))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(ErrorMessage.REQUIRED_FIELD.format("restaurantId"));
        verifyNoInteractions(restaurantRepository, dishRepository);
    }

    @Test
    void shouldRejectARestaurantThatDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> listDishesUseCase.listDishes(RESTAURANT_ID, CATEGORY_ID, PAGE_QUERY))
                .isInstanceOf(NotFoundException.class)
                .hasMessage(ErrorMessage.RESTAURANT_NOT_FOUND.format(RESTAURANT_ID));
        verifyNoInteractions(dishRepository);
    }

    private void givenAnExistingRestaurant() {
        Restaurant storedRestaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(storedRestaurant));
    }

    private static PageResult<Dish> pageWithOneDish() {
        Dish storedDish = Dish.builder()
                .id(10L)
                .name("Bandeja paisa")
                .build();
        return new PageResult<>(List.of(storedDish), 6, 2);
    }
}

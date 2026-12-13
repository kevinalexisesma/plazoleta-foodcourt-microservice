package com.pragma.plazoleta.foodcourt.usecase.createdish;

import com.pragma.plazoleta.foodcourt.model.category.gateways.CategoryRepository;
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
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateDishUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long CATEGORY_ID = 3L;
    private static final Long OWNER_ID = 2L;

    @Mock
    private DishRepository dishRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CreateDishUseCase createDishUseCase;

    @Captor
    private ArgumentCaptor<Dish> dishCaptor;

    private static Dish validDish() {
        return Dish.builder()
                .name("Hamburguesa clásica")
                .price(25000)
                .description("Carne de res, queso cheddar y papas a la francesa")
                .imageUrl("https://cdn.example.com/dishes/hamburguesa.png")
                .categoryId(CATEGORY_ID)
                .restaurantId(RESTAURANT_ID)
                .build();
    }

    private void givenRestaurantExists() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(OWNER_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private void givenCategoryExists(boolean exists) {
        when(categoryRepository.existsById(CATEGORY_ID)).thenReturn(exists);
    }

    @Test
    void shouldReturnDishSavedByRepository() {
        Dish savedDish = validDish().toBuilder()
                .id(10L)
                .active(true)
                .build();
        givenRestaurantExists();
        givenCategoryExists(true);
        when(dishRepository.save(any(Dish.class))).thenReturn(savedDish);

        Dish result = createDishUseCase.createDish(validDish(), OWNER_ID);

        assertThat(result).isSameAs(savedDish);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(booleans = false)
    void shouldSaveNewDishAsActiveAndWithoutTheIdSentInTheRequest(Boolean requestedActive) {
        Dish request = validDish().toBuilder()
                .id(99L)
                .active(requestedActive)
                .build();
        givenRestaurantExists();
        givenCategoryExists(true);

        createDishUseCase.createDish(request, OWNER_ID);

        verify(dishRepository).save(dishCaptor.capture());
        Dish dishToSave = dishCaptor.getValue();
        assertThat(dishToSave.getId()).isNull();
        assertThat(dishToSave.getActive()).isTrue();
        assertThat(dishToSave)
                .usingRecursiveComparison()
                .ignoringFields("id", "active")
                .isEqualTo(request);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenDishIsInvalid() {
        Dish request = validDish().toBuilder()
                .price(0)
                .build();

        assertThatThrownBy(() -> createDishUseCase.createDish(request, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("The price must be a positive integer greater than 0");

        verifyNoInteractions(restaurantRepository, categoryRepository, dishRepository);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createDishUseCase.createDish(validDish(), OWNER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 1 does not exist");

        verifyNoInteractions(categoryRepository, dishRepository);
    }

    @Test
    void shouldThrowForbiddenAndNotSaveWhenUserIsNotTheRestaurantOwner() {
        givenRestaurantExists();

        assertThatThrownBy(() -> createDishUseCase.createDish(validDish(), 5L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 5 is not the owner of restaurant 1");

        verifyNoInteractions(categoryRepository, dishRepository);
    }

    @Test
    void shouldThrowAndNotSaveWhenCategoryDoesNotExist() {
        givenRestaurantExists();
        givenCategoryExists(false);

        assertThatThrownBy(() -> createDishUseCase.createDish(validDish(), OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Category 3 does not exist");

        verifyNoInteractions(dishRepository);
    }
}

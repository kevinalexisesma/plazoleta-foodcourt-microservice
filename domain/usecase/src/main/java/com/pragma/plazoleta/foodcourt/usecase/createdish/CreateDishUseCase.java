package com.pragma.plazoleta.foodcourt.usecase.createdish;

import com.pragma.plazoleta.foodcourt.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishValidator;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantOwnershipValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;

    public Dish createDish(Dish dish, Long userId) {
        DishValidator.validate(dish);
        RestaurantOwnershipValidator.validateOwnership(dish.getRestaurantId(), userId, restaurantRepository);
        validateCategoryExists(dish.getCategoryId());

        Dish dishToSave = dish.toBuilder()
                .id(null)
                .active(true)
                .build();

        return dishRepository.save(dishToSave);
    }

    private void validateCategoryExists(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new DomainValidationException(ErrorMessage.CATEGORY_NOT_FOUND.format(categoryId));
        }
    }
}

package com.pragma.plazoleta.foodcourt.usecase.createdish;

import com.pragma.plazoleta.foodcourt.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishValidator;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;

    public Dish createDish(Dish dish, Long userId) {
        DishValidator.validate(dish);
        Restaurant restaurant = findRestaurant(dish.getRestaurantId());
        RestaurantValidator.validateOwnership(restaurant, userId);
        validateCategoryExists(dish.getCategoryId());

        Dish dishToSave = dish.toBuilder()
                .id(null)
                .active(true)
                .build();

        return dishRepository.save(dishToSave);
    }

    private Restaurant findRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId)));
    }

    private void validateCategoryExists(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new DomainValidationException(ErrorMessage.CATEGORY_NOT_FOUND.format(categoryId));
        }
    }
}

package com.pragma.plazoleta.foodcourt.usecase.updatedish;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishValidator;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish updateDish(Long dishId, DishUpdate dishUpdate, Long userId) {
        DishValidator.validateUpdate(dishUpdate);
        Dish dish = findDish(dishId);
        RestaurantValidator.validateOwnership(findRestaurant(dish.getRestaurantId()), userId);

        return dishRepository.save(applyChanges(dish, dishUpdate));
    }

    private Dish findDish(Long dishId) {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.DISH_NOT_FOUND.format(dishId)));
    }

    private Restaurant findRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId)));
    }

    private Dish applyChanges(Dish dish, DishUpdate dishUpdate) {
        return dish.toBuilder()
                .price(dishUpdate.hasPrice() ? dishUpdate.price() : dish.getPrice())
                .description(dishUpdate.hasDescription() ? dishUpdate.description() : dish.getDescription())
                .build();
    }
}

package com.pragma.plazoleta.foodcourt.usecase.updatedish;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishValidator;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantOwnershipValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish updateDish(Long dishId, DishUpdate dishUpdate, Long userId) {
        DishValidator.validateUpdate(dishUpdate);
        Dish dish = DishExistenceValidator.validateExists(dishId, dishRepository);
        RestaurantOwnershipValidator.validateOwnership(dish.getRestaurantId(), userId, restaurantRepository);

        return dishRepository.save(applyChanges(dish, dishUpdate));
    }

    private Dish applyChanges(Dish dish, DishUpdate dishUpdate) {
        return dish.toBuilder()
                .price(dishUpdate.hasPrice() ? dishUpdate.price() : dish.getPrice())
                .description(dishUpdate.hasDescription() ? dishUpdate.description() : dish.getDescription())
                .build();
    }
}

package com.pragma.plazoleta.foodcourt.usecase.changedishstatus;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.dish.validator.DishExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ChangeDishStatusUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish changeDishStatus(Long dishId, Boolean active, Long userId) {
        RequiredFieldValidator.validateRequired("active", active);
        Dish dish = DishExistenceValidator.validateExists(dishId, dishRepository);
        RestaurantOwnershipValidator.validateOwnership(dish.getRestaurantId(), userId, restaurantRepository);

        Dish dishToSave = dish.toBuilder()
                .active(active)
                .build();

        return dishRepository.save(dishToSave);
    }
}

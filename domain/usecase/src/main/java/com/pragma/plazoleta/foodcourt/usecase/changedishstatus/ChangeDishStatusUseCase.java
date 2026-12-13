package com.pragma.plazoleta.foodcourt.usecase.changedishstatus;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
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
        Dish dish = findDish(dishId);
        RestaurantOwnershipValidator.validateOwnership(dish.getRestaurantId(), userId, restaurantRepository);

        Dish dishToSave = dish.toBuilder()
                .active(active)
                .build();

        return dishRepository.save(dishToSave);
    }

    private Dish findDish(Long dishId) {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.DISH_NOT_FOUND.format(dishId)));
    }
}

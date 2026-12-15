package com.pragma.plazoleta.foodcourt.usecase.listdishes;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListDishesUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public PageResult<Dish> listDishes(Long restaurantId, Long categoryId, PageQuery pageQuery) {
        RequiredFieldValidator.validateRequired("restaurantId", restaurantId);
        RestaurantExistenceValidator.validateExists(restaurantId, restaurantRepository);

        return dishRepository.findActiveByRestaurantId(restaurantId, categoryId, pageQuery);
    }
}

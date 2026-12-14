package com.pragma.plazoleta.foodcourt.usecase.listdishes;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListDishesUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public PageResult<Dish> listDishes(Long restaurantId, Long categoryId, PageQuery pageQuery) {
        validateRestaurantExists(restaurantId);

        return dishRepository.findActiveByRestaurantId(restaurantId, categoryId, pageQuery);
    }

    private void validateRestaurantExists(Long restaurantId) {
        if (restaurantRepository.findById(restaurantId).isEmpty()) {
            throw new NotFoundException(ErrorMessage.RESTAURANT_NOT_FOUND.format(restaurantId));
        }
    }
}

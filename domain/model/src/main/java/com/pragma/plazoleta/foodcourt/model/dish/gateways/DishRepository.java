package com.pragma.plazoleta.foodcourt.model.dish.gateways;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;

import java.util.List;
import java.util.Optional;

public interface DishRepository {

    Dish save(Dish dish);

    Optional<Dish> findById(Long id);

    PageResult<Dish> findActiveByRestaurantId(Long restaurantId, Long categoryId, PageQuery pageQuery);

    List<Dish> findActiveByRestaurantIdAndIds(Long restaurantId, List<Long> dishIds);
}

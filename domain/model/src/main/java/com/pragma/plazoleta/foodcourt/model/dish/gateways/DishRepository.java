package com.pragma.plazoleta.foodcourt.model.dish.gateways;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;

import java.util.Optional;

public interface DishRepository {

    Dish save(Dish dish);

    Optional<Dish> findById(Long id);
}

package com.pragma.plazoleta.foodcourt.model.dish.gateways;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;

public interface DishRepository {

    Dish save(Dish dish);
}

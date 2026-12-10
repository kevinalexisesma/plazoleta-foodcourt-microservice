package com.pragma.plazoleta.foodcourt.model.restaurant.gateways;

import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

public interface RestaurantRepository {

    Restaurant save(Restaurant restaurant);
}

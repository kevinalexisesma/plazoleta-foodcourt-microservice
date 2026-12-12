package com.pragma.plazoleta.foodcourt.model.restaurant.gateways;

import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {

    Restaurant save(Restaurant restaurant);

    Optional<Restaurant> findById(Long id);

    boolean existsByNit(String nit);
}

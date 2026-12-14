package com.pragma.plazoleta.foodcourt.model.restaurant.gateways;

import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {

    Restaurant save(Restaurant restaurant);

    Optional<Restaurant> findById(Long id);

    PageResult<Restaurant> findAll(PageQuery pageQuery);

    boolean existsByNit(String nit);
}

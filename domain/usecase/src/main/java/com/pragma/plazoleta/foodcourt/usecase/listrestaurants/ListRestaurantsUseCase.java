package com.pragma.plazoleta.foodcourt.usecase.listrestaurants;

import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListRestaurantsUseCase {

    private final RestaurantRepository restaurantRepository;

    public PageResult<Restaurant> listRestaurants(PageQuery pageQuery) {
        return restaurantRepository.findAll(pageQuery);
    }
}

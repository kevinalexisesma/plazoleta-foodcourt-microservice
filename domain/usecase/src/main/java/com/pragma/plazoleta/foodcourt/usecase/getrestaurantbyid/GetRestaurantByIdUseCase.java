package com.pragma.plazoleta.foodcourt.usecase.getrestaurantbyid;

import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantExistenceValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetRestaurantByIdUseCase {

    private final RestaurantRepository restaurantRepository;

    public Restaurant getRestaurantById(Long id) {
        return RestaurantExistenceValidator.validateExists(id, restaurantRepository);
    }
}

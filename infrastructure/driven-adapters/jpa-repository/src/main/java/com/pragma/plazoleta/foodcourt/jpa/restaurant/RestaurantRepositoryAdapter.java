package com.pragma.plazoleta.foodcourt.jpa.restaurant;

import com.pragma.plazoleta.foodcourt.jpa.mapper.RestaurantDataMapper;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RestaurantRepositoryAdapter implements RestaurantRepository {

    private final RestaurantDataRepository restaurantDataRepository;

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantData savedRestaurant = restaurantDataRepository.save(RestaurantDataMapper.toData(restaurant));
        return RestaurantDataMapper.toDomain(savedRestaurant);
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        return restaurantDataRepository.findById(id)
                .map(RestaurantDataMapper::toDomain);
    }
}

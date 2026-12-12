package com.pragma.plazoleta.foodcourt.jpa.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantDataRepository extends JpaRepository<RestaurantData, Long> {

    boolean existsByNit(String nit);
}

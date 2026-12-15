package com.pragma.plazoleta.foodcourt.jpa.dish;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DishDataRepository extends JpaRepository<DishData, Long> {

    @Query("""
            SELECT dish FROM DishData dish
            WHERE dish.restaurantId = :restaurantId
              AND dish.active = true
              AND (:categoryId IS NULL OR dish.categoryId = :categoryId)
            """)
    Page<DishData> findActiveByRestaurantId(@Param("restaurantId") Long restaurantId,
                                            @Param("categoryId") Long categoryId,
                                            Pageable pageable);

    List<DishData> findByRestaurantIdAndActiveTrueAndIdIn(Long restaurantId, List<Long> ids);
}

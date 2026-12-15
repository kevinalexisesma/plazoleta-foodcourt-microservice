package com.pragma.plazoleta.foodcourt.jpa.order;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface OrderDataRepository extends JpaRepository<OrderData, Long> {

    boolean existsByClientIdAndStatusIn(Long clientId, Set<OrderStatus> statuses);

    Page<OrderData> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, Pageable pageable);
}

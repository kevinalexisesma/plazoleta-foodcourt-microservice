package com.pragma.plazoleta.foodcourt.jpa.order;

import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface OrderDataRepository extends JpaRepository<OrderData, Long> {

    @Modifying
    @Query("""
            UPDATE OrderData orderData
            SET orderData.status = :status, orderData.employeeId = :employeeId, orderData.pin = :pin
            WHERE orderData.id = :id
              AND orderData.status = :expectedStatus
            """)
    int updateIfStatus(@Param("id") Long id,
                       @Param("expectedStatus") OrderStatus expectedStatus,
                       @Param("status") OrderStatus status,
                       @Param("employeeId") Long employeeId,
                       @Param("pin") String pin);

    boolean existsByClientIdAndStatusIn(Long clientId, Set<OrderStatus> statuses);

    Page<OrderData> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, Pageable pageable);
}

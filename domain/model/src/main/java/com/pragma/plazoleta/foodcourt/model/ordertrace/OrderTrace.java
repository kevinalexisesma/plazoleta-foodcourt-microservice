package com.pragma.plazoleta.foodcourt.model.ordertrace;

import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderTrace {

    private Long orderId;
    private Long restaurantId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private Long employeeId;
    private Instant changedAt;

    public static OrderTrace forCreation(Order createdOrder) {
        return OrderTrace.builder()
                .orderId(createdOrder.getId())
                .restaurantId(createdOrder.getRestaurantId())
                .newStatus(createdOrder.getStatus())
                .changedAt(createdOrder.getCreatedAt())
                .build();
    }

    public static OrderTrace forChange(Order previousOrder, Order changedOrder, Long employeeId) {
        return OrderTrace.builder()
                .orderId(changedOrder.getId())
                .restaurantId(changedOrder.getRestaurantId())
                .previousStatus(previousOrder.getStatus())
                .newStatus(changedOrder.getStatus())
                .employeeId(employeeId)
                .changedAt(Instant.now().truncatedTo(ChronoUnit.MILLIS))
                .build();
    }
}

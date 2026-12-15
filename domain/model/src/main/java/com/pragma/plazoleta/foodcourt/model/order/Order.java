package com.pragma.plazoleta.foodcourt.model.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Order {

    private Long id;
    private Long clientId;
    private Long restaurantId;
    private Long employeeId;
    private OrderStatus status;
    private String pin;
    private Instant createdAt;
    private List<OrderDish> dishes;
}

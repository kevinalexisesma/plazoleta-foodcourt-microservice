package com.pragma.plazoleta.foodcourt.jpa.mapper;

import com.pragma.plazoleta.foodcourt.jpa.order.OrderData;
import com.pragma.plazoleta.foodcourt.jpa.order.OrderDishData;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;

public final class OrderDataMapper {

    private OrderDataMapper() {}

    public static OrderData toData(Order order) {
        return OrderData.builder()
                .id(order.getId())
                .clientId(order.getClientId())
                .restaurantId(order.getRestaurantId())
                .employeeId(order.getEmployeeId())
                .status(order.getStatus())
                .pin(order.getPin())
                .createdAt(order.getCreatedAt())
                .dishes(order.getDishes().stream()
                        .map(dish -> new OrderDishData(dish.dishId(), dish.quantity()))
                        .toList())
                .build();
    }

    public static Order toDomain(OrderData orderData) {
        return Order.builder()
                .id(orderData.getId())
                .clientId(orderData.getClientId())
                .restaurantId(orderData.getRestaurantId())
                .employeeId(orderData.getEmployeeId())
                .status(orderData.getStatus())
                .pin(orderData.getPin())
                .createdAt(orderData.getCreatedAt())
                .dishes(orderData.getDishes().stream()
                        .map(dish -> new OrderDish(dish.dishId(), dish.quantity()))
                        .toList())
                .build();
    }
}

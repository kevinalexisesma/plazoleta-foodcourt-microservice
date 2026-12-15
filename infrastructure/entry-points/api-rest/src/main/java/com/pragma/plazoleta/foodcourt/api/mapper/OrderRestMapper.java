package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.OrderDishResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderPageResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderResponse;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;

import java.util.List;
import java.util.stream.Stream;

public final class OrderRestMapper {

    private OrderRestMapper() {}

    public static Order toDomain(Long clientId, CreateOrderRequest request) {
        return Order.builder()
                .clientId(clientId)
                .restaurantId(request.restaurantId())
                .dishes(Stream.ofNullable(request.dishes())
                        .flatMap(List::stream)
                        .map(dish -> new OrderDish(dish.dishId(), dish.quantity()))
                        .toList())
                .build();
    }

    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getClientId(),
                order.getRestaurantId(),
                order.getEmployeeId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getDishes().stream()
                        .map(dish -> new OrderDishResponse(dish.dishId(), dish.quantity()))
                        .toList()
        );
    }

    public static OrderPageResponse toPageResponse(PageResult<Order> orders, PageQuery pageQuery) {
        return new OrderPageResponse(
                orders.content().stream()
                        .map(OrderRestMapper::toResponse)
                        .toList(),
                pageQuery.page(),
                pageQuery.size(),
                orders.totalElements(),
                orders.totalPages()
        );
    }
}

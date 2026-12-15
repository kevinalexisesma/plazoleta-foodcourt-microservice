package com.pragma.plazoleta.foodcourt.model.order.gateways;

import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;

import java.util.Set;

public interface OrderRepository {

    Order save(Order order);

    boolean existsByClientIdAndStatusIn(Long clientId, Set<OrderStatus> statuses);

    PageResult<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, PageQuery pageQuery);
}

package com.pragma.plazoleta.foodcourt.usecase.listorders;

import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public PageResult<Order> listOrders(Long restaurantId, OrderStatus status, PageQuery pageQuery) {
        RequiredFieldValidator.validateRequired("status", status);

        return orderRepository.findByRestaurantIdAndStatus(restaurantId, status, pageQuery);
    }
}

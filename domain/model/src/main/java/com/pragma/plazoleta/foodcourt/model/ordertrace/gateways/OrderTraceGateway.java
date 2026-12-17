package com.pragma.plazoleta.foodcourt.model.ordertrace.gateways;

import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;

import java.util.List;

public interface OrderTraceGateway {

    List<OrderTrace> findByOrderId(Long orderId);

    OrderEfficiency findEfficiencyByRestaurantId(Long restaurantId);
}

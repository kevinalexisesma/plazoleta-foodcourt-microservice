package com.pragma.plazoleta.foodcourt.usecase.listordertraces;

import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderClientValidator;
import com.pragma.plazoleta.foodcourt.model.order.validator.OrderExistenceValidator;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTraceGateway;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ListOrderTracesUseCase {

    private final OrderRepository orderRepository;
    private final OrderTraceGateway orderTraceGateway;

    public List<OrderTrace> listOrderTraces(Long orderId, Long clientId) {
        Order order = OrderExistenceValidator.validateExists(orderId, orderRepository);
        OrderClientValidator.validateSameClient(order, clientId);

        return orderTraceGateway.findByOrderId(orderId);
    }
}

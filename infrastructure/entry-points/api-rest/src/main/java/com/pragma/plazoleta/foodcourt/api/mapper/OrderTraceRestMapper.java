package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.OrderTraceResponse;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;

import java.util.List;

public final class OrderTraceRestMapper {

    private OrderTraceRestMapper() {}

    public static List<OrderTraceResponse> toResponse(List<OrderTrace> orderTraces) {
        return orderTraces.stream()
                .map(orderTrace -> new OrderTraceResponse(
                        orderTrace.getPreviousStatus(),
                        orderTrace.getNewStatus(),
                        orderTrace.getEmployeeId(),
                        orderTrace.getChangedAt()))
                .toList();
    }
}

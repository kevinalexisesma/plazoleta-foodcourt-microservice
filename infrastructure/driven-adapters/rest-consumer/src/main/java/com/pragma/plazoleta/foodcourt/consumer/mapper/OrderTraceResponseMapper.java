package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.traceability.OrderTraceResponse;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;

public final class OrderTraceResponseMapper {

    private OrderTraceResponseMapper() {}

    public static OrderTrace toDomain(OrderTraceResponse response) {
        return OrderTrace.builder()
                .orderId(response.orderId())
                .previousStatus(response.previousStatus())
                .newStatus(response.newStatus())
                .employeeId(response.employeeId())
                .changedAt(response.changedAt())
                .build();
    }
}

package com.pragma.plazoleta.foodcourt.consumer.mapper;

import com.pragma.plazoleta.foodcourt.consumer.traceability.EmployeeEfficiencyResponse;
import com.pragma.plazoleta.foodcourt.consumer.traceability.OrderDurationResponse;
import com.pragma.plazoleta.foodcourt.consumer.traceability.OrderEfficiencyResponse;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.EmployeeEfficiency;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderDuration;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;

import java.time.Duration;
import java.util.List;

public final class OrderEfficiencyResponseMapper {

    private OrderEfficiencyResponseMapper() {}

    public static OrderEfficiency toDomain(OrderEfficiencyResponse response) {
        if (response == null) {
            return new OrderEfficiency(List.of(), List.of());
        }
        return new OrderEfficiency(
                response.orders().stream().map(OrderEfficiencyResponseMapper::toDomain).toList(),
                response.employeeRanking().stream().map(OrderEfficiencyResponseMapper::toDomain).toList()
        );
    }

    private static OrderDuration toDomain(OrderDurationResponse response) {
        return new OrderDuration(
                response.orderId(),
                response.employeeId(),
                response.createdAt(),
                response.deliveredAt(),
                Duration.ofSeconds(response.durationSeconds())
        );
    }

    private static EmployeeEfficiency toDomain(EmployeeEfficiencyResponse response) {
        return new EmployeeEfficiency(
                response.employeeId(),
                response.deliveredOrders(),
                Duration.ofSeconds(response.averageDurationSeconds())
        );
    }
}

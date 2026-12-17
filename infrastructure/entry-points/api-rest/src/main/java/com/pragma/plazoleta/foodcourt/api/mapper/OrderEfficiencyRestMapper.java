package com.pragma.plazoleta.foodcourt.api.mapper;

import com.pragma.plazoleta.foodcourt.api.dto.EmployeeEfficiencyResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderDurationResponse;
import com.pragma.plazoleta.foodcourt.api.dto.OrderEfficiencyResponse;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.EmployeeEfficiency;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderDuration;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;

public final class OrderEfficiencyRestMapper {

    private OrderEfficiencyRestMapper() {}

    public static OrderEfficiencyResponse toResponse(OrderEfficiency orderEfficiency) {
        return new OrderEfficiencyResponse(
                orderEfficiency.orders().stream().map(OrderEfficiencyRestMapper::toResponse).toList(),
                orderEfficiency.employeeRanking().stream().map(OrderEfficiencyRestMapper::toResponse).toList()
        );
    }

    private static OrderDurationResponse toResponse(OrderDuration orderDuration) {
        return new OrderDurationResponse(
                orderDuration.orderId(),
                orderDuration.employeeId(),
                orderDuration.createdAt(),
                orderDuration.deliveredAt(),
                orderDuration.duration().toSeconds()
        );
    }

    private static EmployeeEfficiencyResponse toResponse(EmployeeEfficiency employeeEfficiency) {
        return new EmployeeEfficiencyResponse(
                employeeEfficiency.employeeId(),
                employeeEfficiency.deliveredOrders(),
                employeeEfficiency.averageDuration().toSeconds()
        );
    }
}

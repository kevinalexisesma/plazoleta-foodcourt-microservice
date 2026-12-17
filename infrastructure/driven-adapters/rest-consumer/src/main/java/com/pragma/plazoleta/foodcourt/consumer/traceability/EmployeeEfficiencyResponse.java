package com.pragma.plazoleta.foodcourt.consumer.traceability;

public record EmployeeEfficiencyResponse(Long employeeId, int deliveredOrders, long averageDurationSeconds) {
}

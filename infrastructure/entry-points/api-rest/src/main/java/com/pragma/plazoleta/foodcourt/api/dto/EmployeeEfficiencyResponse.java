package com.pragma.plazoleta.foodcourt.api.dto;

public record EmployeeEfficiencyResponse(Long employeeId, int deliveredOrders, long averageDurationSeconds) {
}

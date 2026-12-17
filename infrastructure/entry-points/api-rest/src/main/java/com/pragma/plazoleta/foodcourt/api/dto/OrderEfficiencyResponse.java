package com.pragma.plazoleta.foodcourt.api.dto;

import java.util.List;

public record OrderEfficiencyResponse(
        List<OrderDurationResponse> orders,
        List<EmployeeEfficiencyResponse> employeeRanking
) {
}

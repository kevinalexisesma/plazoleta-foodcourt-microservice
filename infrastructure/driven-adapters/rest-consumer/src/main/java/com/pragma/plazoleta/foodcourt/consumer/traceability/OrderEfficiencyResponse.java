package com.pragma.plazoleta.foodcourt.consumer.traceability;

import java.util.List;

public record OrderEfficiencyResponse(
        List<OrderDurationResponse> orders,
        List<EmployeeEfficiencyResponse> employeeRanking
) {
}

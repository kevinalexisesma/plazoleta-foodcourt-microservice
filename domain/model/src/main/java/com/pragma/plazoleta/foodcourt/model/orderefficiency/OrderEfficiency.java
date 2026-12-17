package com.pragma.plazoleta.foodcourt.model.orderefficiency;

import java.util.List;

public record OrderEfficiency(List<OrderDuration> orders, List<EmployeeEfficiency> employeeRanking) {
}

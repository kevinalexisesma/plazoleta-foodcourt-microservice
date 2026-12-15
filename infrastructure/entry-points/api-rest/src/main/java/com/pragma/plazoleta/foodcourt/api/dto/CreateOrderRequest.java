package com.pragma.plazoleta.foodcourt.api.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import java.util.List;

public record CreateOrderRequest(
        @JsonSetter(contentNulls = Nulls.FAIL) List<OrderDishRequest> dishes
) {
}

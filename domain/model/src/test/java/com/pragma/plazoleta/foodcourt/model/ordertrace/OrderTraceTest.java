package com.pragma.plazoleta.foodcourt.model.ordertrace;

import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class OrderTraceTest {

    private static final Long ORDER_ID = 7L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long EMPLOYEE_ID = 20L;
    private static final Instant CREATED_AT = Instant.parse("2026-12-16T10:00:00Z");

    private static Order order(OrderStatus status) {
        return Order.builder()
                .id(ORDER_ID)
                .clientId(10L)
                .restaurantId(RESTAURANT_ID)
                .status(status)
                .createdAt(CREATED_AT)
                .build();
    }

    @Test
    void shouldTraceTheCreationOfTheRestaurantOrderWithoutPreviousStatusNorEmployeeAtTheOrderDate() {
        OrderTrace trace = OrderTrace.forCreation(order(OrderStatus.PENDING));

        assertThat(trace)
                .usingRecursiveComparison()
                .isEqualTo(new OrderTrace(ORDER_ID, RESTAURANT_ID, null, OrderStatus.PENDING, null, CREATED_AT));
    }

    @Test
    void shouldTraceTheChangeBetweenBothStatusesWithTheEmployeeAndTheCurrentTimeInMilliseconds() {
        Instant before = Instant.now().truncatedTo(ChronoUnit.MILLIS);

        OrderTrace trace = OrderTrace.forChange(
                order(OrderStatus.PENDING), order(OrderStatus.IN_PREPARATION), EMPLOYEE_ID);

        assertThat(trace)
                .usingRecursiveComparison()
                .ignoringFields("changedAt")
                .isEqualTo(new OrderTrace(
                        ORDER_ID, RESTAURANT_ID, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, EMPLOYEE_ID, null));
        assertThat(trace.getChangedAt())
                .isBetween(before, Instant.now())
                .isEqualTo(trace.getChangedAt().truncatedTo(ChronoUnit.MILLIS));
    }
}

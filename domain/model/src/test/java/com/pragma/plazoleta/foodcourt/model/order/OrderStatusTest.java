package com.pragma.plazoleta.foodcourt.model.order;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void shouldKeepTheStatusesOfAnOrderInProgress() {
        assertThat(OrderStatus.IN_PROGRESS_STATUSES)
                .containsExactlyInAnyOrder(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.READY);
    }
}

package com.pragma.plazoleta.foodcourt.model.order;

import java.util.Set;

public enum OrderStatus {

    PENDING,
    IN_PREPARATION,
    READY,
    DELIVERED,
    CANCELLED;

    public static final Set<OrderStatus> IN_PROGRESS_STATUSES = Set.of(PENDING, IN_PREPARATION, READY);
}

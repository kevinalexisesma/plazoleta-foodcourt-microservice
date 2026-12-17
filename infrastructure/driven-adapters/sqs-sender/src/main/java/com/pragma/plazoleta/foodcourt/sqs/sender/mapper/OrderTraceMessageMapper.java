package com.pragma.plazoleta.foodcourt.sqs.sender.mapper;

import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.sqs.sender.OrderTraceMessage;

public final class OrderTraceMessageMapper {

    private OrderTraceMessageMapper() {}

    public static OrderTraceMessage toMessage(OrderTrace orderTrace) {
        return new OrderTraceMessage(
                orderTrace.getOrderId(),
                orderTrace.getRestaurantId(),
                orderTrace.getPreviousStatus(),
                orderTrace.getNewStatus(),
                orderTrace.getEmployeeId(),
                orderTrace.getChangedAt()
        );
    }
}

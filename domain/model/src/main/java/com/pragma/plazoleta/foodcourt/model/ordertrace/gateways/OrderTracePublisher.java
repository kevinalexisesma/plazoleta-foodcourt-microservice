package com.pragma.plazoleta.foodcourt.model.ordertrace.gateways;

import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;

public interface OrderTracePublisher {

    void publish(OrderTrace orderTrace);
}

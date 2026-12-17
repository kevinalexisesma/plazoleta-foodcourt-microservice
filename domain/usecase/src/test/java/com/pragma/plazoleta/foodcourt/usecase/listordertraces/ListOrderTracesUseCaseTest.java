package com.pragma.plazoleta.foodcourt.usecase.listordertraces;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTraceGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListOrderTracesUseCaseTest {

    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 10L;
    private static final Long OTHER_CLIENT_ID = 11L;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderTraceGateway orderTraceGateway;

    @InjectMocks
    private ListOrderTracesUseCase listOrderTracesUseCase;

    private void givenOrderOfTheClient() {
        Order order = Order.builder()
                .id(ORDER_ID)
                .clientId(CLIENT_ID)
                .status(OrderStatus.IN_PREPARATION)
                .build();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
    }

    @Test
    void shouldReturnTheTracesOfTheClientOrder() {
        givenOrderOfTheClient();
        List<OrderTrace> traces = List.of(
                new OrderTrace(ORDER_ID, 1L, null, OrderStatus.PENDING, null, Instant.parse("2026-12-16T10:00:00Z")),
                new OrderTrace(ORDER_ID, 1L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, 20L,
                        Instant.parse("2026-12-16T10:05:00Z")));
        when(orderTraceGateway.findByOrderId(ORDER_ID)).thenReturn(traces);

        List<OrderTrace> result = listOrderTracesUseCase.listOrderTraces(ORDER_ID, CLIENT_ID);

        assertThat(result).isSameAs(traces);
    }

    @Test
    void shouldThrowNotFoundAndNotAskForTracesWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> listOrderTracesUseCase.listOrderTraces(ORDER_ID, CLIENT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");

        verifyNoInteractions(orderTraceGateway);
    }

    @Test
    void shouldThrowForbiddenAndNotAskForTracesWhenOrderBelongsToAnotherClient() {
        givenOrderOfTheClient();

        assertThatThrownBy(() -> listOrderTracesUseCase.listOrderTraces(ORDER_ID, OTHER_CLIENT_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to client 11");

        verifyNoInteractions(orderTraceGateway);
    }

    @Test
    void shouldPropagateTheFailureOfTheTraceabilityService() {
        givenOrderOfTheClient();
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.TRACEABILITY_SERVICE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        when(orderTraceGateway.findByOrderId(ORDER_ID)).thenThrow(failure);

        assertThatThrownBy(() -> listOrderTracesUseCase.listOrderTraces(ORDER_ID, CLIENT_ID))
                .isSameAs(failure);
    }
}

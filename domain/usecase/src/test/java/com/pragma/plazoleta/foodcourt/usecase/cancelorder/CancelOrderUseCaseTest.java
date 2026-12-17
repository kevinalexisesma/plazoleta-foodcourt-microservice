package com.pragma.plazoleta.foodcourt.usecase.cancelorder;

import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelOrderUseCaseTest {

    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 10L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OTHER_CLIENT_ID = 11L;
    private static final String CANNOT_BE_CANCELLED =
            "Sorry, your order is already in preparation and cannot be cancelled";
    private static final String ALREADY_CANCELLED = "Your order has already been cancelled";
    private static final Instant CREATED_AT = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderTracePublisher orderTracePublisher;

    @InjectMocks
    private CancelOrderUseCase cancelOrderUseCase;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Captor
    private ArgumentCaptor<OrderTrace> traceCaptor;

    private static Order storedOrder(OrderStatus status) {
        return Order.builder()
                .id(ORDER_ID)
                .clientId(CLIENT_ID)
                .restaurantId(RESTAURANT_ID)
                .status(status)
                .createdAt(CREATED_AT)
                .dishes(List.of(new OrderDish(3L, 2)))
                .build();
    }

    private void givenStoredOrder(OrderStatus status) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(status)));
    }

    private void assertNoUpdate() {
        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldCancelAPendingOrderOfTheClient() {
        givenStoredOrder(OrderStatus.PENDING);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        Order result = cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID);

        verify(orderRepository).updateIfStatus(orderCaptor.capture(), eq(OrderStatus.PENDING));
        assertThat(orderCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(storedOrder(OrderStatus.CANCELLED));
        assertThat(result).isSameAs(orderCaptor.getValue());
    }

    @Test
    void shouldPublishTheCancellationWithoutEmployee() {
        givenStoredOrder(OrderStatus.PENDING);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID);

        verify(orderTracePublisher).publish(traceCaptor.capture());
        assertThat(traceCaptor.getValue())
                .usingRecursiveComparison()
                .ignoringFields("changedAt")
                .isEqualTo(new OrderTrace(
                        ORDER_ID, RESTAURANT_ID, OrderStatus.PENDING, OrderStatus.CANCELLED, null, null));
        assertThat(traceCaptor.getValue().getChangedAt()).isNotNull();
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");

        assertNoUpdate();
    }

    @Test
    void shouldThrowForbiddenAndNotUpdateWhenOrderBelongsToAnotherClient() {
        givenStoredOrder(OrderStatus.PENDING);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, OTHER_CLIENT_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to client 11");

        assertNoUpdate();
    }

    @Test
    void shouldCheckTheClientBeforeTheStatus() {
        givenStoredOrder(OrderStatus.IN_PREPARATION);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, OTHER_CLIENT_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to client 11");
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"PENDING", "CANCELLED"}, mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowConflictAndNotUpdateWhenOrderIsInAnotherStatus(OrderStatus status) {
        givenStoredOrder(status);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage(CANNOT_BE_CANCELLED);

        assertNoUpdate();
    }

    @Test
    void shouldTellTheClientWhenTheOrderIsAlreadyCancelled() {
        givenStoredOrder(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage(ALREADY_CANCELLED);

        assertNoUpdate();
    }

    @Test
    void shouldThrowConflictWhenAnEmployeeTookTheOrderFirst() {
        givenOrderChangedDuringTheCancellation(OrderStatus.IN_PREPARATION);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage(CANNOT_BE_CANCELLED);

        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldTellTheClientWhenAnotherRequestCancelledTheOrderFirst() {
        givenOrderChangedDuringTheCancellation(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> cancelOrderUseCase.cancelOrder(ORDER_ID, CLIENT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage(ALREADY_CANCELLED);

        verifyNoInteractions(orderTracePublisher);
    }

    private void givenOrderChangedDuringTheCancellation(OrderStatus currentStatus) {
        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(storedOrder(OrderStatus.PENDING)), Optional.of(storedOrder(currentStatus)));
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING))).thenReturn(Optional.empty());
    }
}

package com.pragma.plazoleta.foodcourt.usecase.deliverorder;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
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
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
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
class DeliverOrderUseCaseTest {

    private static final Long ORDER_ID = 7L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OTHER_RESTAURANT_ID = 2L;
    private static final Long CHEF_ID = 20L;
    private static final Long EMPLOYEE_ID = 21L;
    private static final String PIN = "048213";
    private static final Instant CREATED_AT = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderTracePublisher orderTracePublisher;

    @InjectMocks
    private DeliverOrderUseCase deliverOrderUseCase;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Captor
    private ArgumentCaptor<OrderTrace> traceCaptor;

    private static Order storedOrder(OrderStatus status, String pin) {
        return Order.builder()
                .id(ORDER_ID)
                .clientId(10L)
                .restaurantId(RESTAURANT_ID)
                .employeeId(CHEF_ID)
                .status(status)
                .pin(pin)
                .createdAt(CREATED_AT)
                .dishes(List.of(new OrderDish(3L, 2)))
                .build();
    }

    private void givenStoredOrder(OrderStatus status, String pin) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(status, pin)));
    }

    private void assertNoUpdate() {
        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldDeliverAReadyOrderWhenThePinMatches() {
        givenStoredOrder(OrderStatus.READY, PIN);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.READY)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        Order result = deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID);

        verify(orderRepository).updateIfStatus(orderCaptor.capture(), eq(OrderStatus.READY));
        assertThat(orderCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(storedOrder(OrderStatus.DELIVERED, PIN));
        assertThat(result).isSameAs(orderCaptor.getValue());
    }

    @Test
    void shouldPublishTheChangeWithTheEmployeeWhoDeliveredTheOrder() {
        givenStoredOrder(OrderStatus.READY, PIN);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.READY)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID);

        verify(orderTracePublisher).publish(traceCaptor.capture());
        assertThat(traceCaptor.getValue())
                .usingRecursiveComparison()
                .ignoringFields("changedAt")
                .isEqualTo(new OrderTrace(
                        ORDER_ID, RESTAURANT_ID, OrderStatus.READY, OrderStatus.DELIVERED, EMPLOYEE_ID, null));
        assertThat(traceCaptor.getValue().getChangedAt()).isNotNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldRejectAMissingPinBeforeLookingForTheOrder(String pin) {
        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, pin, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("pin is required");

        verifyNoInteractions(orderRepository, orderTracePublisher);
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");

        assertNoUpdate();
    }

    @Test
    void shouldThrowForbiddenAndNotUpdateWhenOrderIsFromAnotherRestaurant() {
        givenStoredOrder(OrderStatus.READY, PIN);

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, OTHER_RESTAURANT_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to restaurant 2");

        assertNoUpdate();
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "READY", mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowConflictAndNotUpdateWhenOrderIsNotReady(OrderStatus status) {
        givenStoredOrder(status, PIN);

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not ready");

        assertNoUpdate();
    }

    @Test
    void shouldCheckTheStatusBeforeThePin() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, null);

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not ready");
    }

    @ParameterizedTest
    @ValueSource(strings = {"048214", "48213", "0482130", " 048213"})
    void shouldRejectAPinThatDoesNotMatchAndNotUpdate(String wrongPin) {
        givenStoredOrder(OrderStatus.READY, PIN);

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, wrongPin, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("The PIN does not match order 7");

        assertNoUpdate();
    }

    @Test
    void shouldThrowConflictWhenAnotherDeliveryWonTheRace() {
        givenStoredOrder(OrderStatus.READY, PIN);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.READY))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not ready");

        verifyNoInteractions(orderTracePublisher);
    }
}

package com.pragma.plazoleta.foodcourt.usecase.assignorder;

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
class AssignOrderUseCaseTest {

    private static final Long ORDER_ID = 7L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OTHER_RESTAURANT_ID = 2L;
    private static final Long EMPLOYEE_ID = 20L;
    private static final Instant CREATED_AT = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderTracePublisher orderTracePublisher;

    @InjectMocks
    private AssignOrderUseCase assignOrderUseCase;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Captor
    private ArgumentCaptor<OrderTrace> traceCaptor;

    private static Order storedOrder(OrderStatus status) {
        return Order.builder()
                .id(ORDER_ID)
                .clientId(10L)
                .restaurantId(RESTAURANT_ID)
                .status(status)
                .createdAt(CREATED_AT)
                .dishes(List.of(new OrderDish(3L, 2)))
                .build();
    }

    private void givenStoredOrder(OrderStatus status) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(status)));
    }

    @Test
    void shouldAssignTheEmployeeAndMoveTheOrderToInPreparation() {
        givenStoredOrder(OrderStatus.PENDING);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        Order result = assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, RESTAURANT_ID);

        verify(orderRepository).updateIfStatus(orderCaptor.capture(), eq(OrderStatus.PENDING));
        Order expectedOrder = storedOrder(OrderStatus.IN_PREPARATION).toBuilder()
                .employeeId(EMPLOYEE_ID)
                .build();
        assertThat(orderCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(expectedOrder);
        assertThat(result).isSameAs(orderCaptor.getValue());
    }

    @Test
    void shouldPublishTheChangeWithTheEmployeeWhoTookTheOrder() {
        givenStoredOrder(OrderStatus.PENDING);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));

        assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, RESTAURANT_ID);

        verify(orderTracePublisher).publish(traceCaptor.capture());
        assertThat(traceCaptor.getValue())
                .usingRecursiveComparison()
                .ignoringFields("changedAt")
                .isEqualTo(new OrderTrace(
                        ORDER_ID, RESTAURANT_ID, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, EMPLOYEE_ID, null));
        assertThat(traceCaptor.getValue().getChangedAt()).isNotNull();
    }

    @Test
    void shouldThrowNotFoundAndNotUpdateWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldThrowForbiddenAndNotUpdateWhenOrderIsFromAnotherRestaurant() {
        givenStoredOrder(OrderStatus.PENDING);

        assertThatThrownBy(() -> assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, OTHER_RESTAURANT_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 does not belong to restaurant 2");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldCheckTheRestaurantBeforeTheStatus() {
        givenStoredOrder(OrderStatus.IN_PREPARATION);

        assertThatThrownBy(() -> assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, OTHER_RESTAURANT_ID))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "PENDING", mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowConflictAndNotUpdateWhenOrderIsNotPending(OrderStatus status) {
        givenStoredOrder(status);

        assertThatThrownBy(() -> assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not pending");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(orderTracePublisher);
    }

    @Test
    void shouldThrowConflictWhenAnotherEmployeeTookTheOrderFirst() {
        givenStoredOrder(OrderStatus.PENDING);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDING))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignOrderUseCase.assignOrder(ORDER_ID, EMPLOYEE_ID, RESTAURANT_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not pending");

        verifyNoInteractions(orderTracePublisher);
    }
}

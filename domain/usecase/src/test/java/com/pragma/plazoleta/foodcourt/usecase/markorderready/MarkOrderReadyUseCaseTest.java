package com.pragma.plazoleta.foodcourt.usecase.markorderready;

import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.InvalidStatusChangeException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.notification.gateways.NotificationGateway;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarkOrderReadyUseCaseTest {

    private static final Long ORDER_ID = 7L;
    private static final Long CLIENT_ID = 10L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long EMPLOYEE_ID = 20L;
    private static final Long OTHER_EMPLOYEE_ID = 21L;
    private static final String CLIENT_PHONE = "+573005698325";
    private static final Instant CREATED_AT = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserGateway userGateway;

    @Mock
    private NotificationGateway notificationGateway;

    @Mock
    private OrderTracePublisher orderTracePublisher;

    @InjectMocks
    private MarkOrderReadyUseCase markOrderReadyUseCase;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @Captor
    private ArgumentCaptor<OrderTrace> traceCaptor;

    private static Order storedOrder(OrderStatus status, Long employeeId) {
        return Order.builder()
                .id(ORDER_ID)
                .clientId(CLIENT_ID)
                .restaurantId(RESTAURANT_ID)
                .employeeId(employeeId)
                .status(status)
                .createdAt(CREATED_AT)
                .dishes(List.of(new OrderDish(3L, 2)))
                .build();
    }

    private void givenStoredOrder(OrderStatus status, Long employeeId) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(status, employeeId)));
    }

    private void givenClientWithPhone() {
        User client = User.builder().id(CLIENT_ID).role(Role.CLIENT).cellPhone(CLIENT_PHONE).build();
        when(userGateway.findById(CLIENT_ID)).thenReturn(Optional.of(client));
    }

    private void givenTheOrderIsStillInPreparation() {
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.IN_PREPARATION)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));
    }

    @Test
    void shouldMoveTheOrderToReadyWithAPinAndSendItToTheClient() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenClientWithPhone();
        givenTheOrderIsStillInPreparation();

        Order result = markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID);

        verify(orderRepository).updateIfStatus(orderCaptor.capture(), eq(OrderStatus.IN_PREPARATION));
        Order readyOrder = orderCaptor.getValue();
        assertThat(readyOrder.getPin()).matches("\\d{6}");
        assertThat(readyOrder)
                .usingRecursiveComparison()
                .isEqualTo(storedOrder(OrderStatus.READY, EMPLOYEE_ID).toBuilder().pin(readyOrder.getPin()).build());
        verify(notificationGateway).sendSms(eq(CLIENT_PHONE), messageCaptor.capture());
        assertThat(messageCaptor.getValue())
                .isEqualTo("Your order 7 is ready. Your pickup PIN is " + readyOrder.getPin());
        assertThat(result).isSameAs(readyOrder);
    }

    @Test
    void shouldPublishTheChangeAfterNotifyingTheClient() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenClientWithPhone();
        givenTheOrderIsStillInPreparation();

        markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID);

        InOrder inOrder = inOrder(notificationGateway, orderTracePublisher);
        inOrder.verify(notificationGateway).sendSms(anyString(), anyString());
        inOrder.verify(orderTracePublisher).publish(traceCaptor.capture());
        assertThat(traceCaptor.getValue())
                .usingRecursiveComparison()
                .ignoringFields("changedAt")
                .isEqualTo(new OrderTrace(
                        ORDER_ID, RESTAURANT_ID, OrderStatus.IN_PREPARATION, OrderStatus.READY, EMPLOYEE_ID, null));
        assertThat(traceCaptor.getValue().getChangedAt()).isNotNull();
    }

    @Test
    void shouldThrowNotFoundAndChangeNothingWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(userGateway, notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldThrowForbiddenAndChangeNothingWhenAnotherEmployeeIsAssigned() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, OTHER_EMPLOYEE_ID);

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 is not assigned to employee 20");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(userGateway, notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldCheckTheAssignedEmployeeBeforeTheStatus() {
        givenStoredOrder(OrderStatus.PENDING, null);

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("Order 7 is not assigned to employee 20");
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "IN_PREPARATION", mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowConflictAndChangeNothingWhenOrderIsNotInPreparation(OrderStatus status) {
        givenStoredOrder(status, EMPLOYEE_ID);

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not in preparation");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(userGateway, notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldThrowNotFoundAndChangeNothingWhenClientDoesNotExist() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        when(userGateway.findById(CLIENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Client 10 does not exist");

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldChangeNothingWhenTheUserServiceFails() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.USER_SERVICE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        when(userGateway.findById(anyLong())).thenThrow(failure);

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isSameAs(failure);

        verify(orderRepository, never()).updateIfStatus(any(Order.class), any(OrderStatus.class));
        verifyNoInteractions(notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldThrowConflictAndNotNotifyWhenTheOrderStoppedBeingInPreparation() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenClientWithPhone();
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.IN_PREPARATION)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isInstanceOf(InvalidStatusChangeException.class)
                .hasMessage("Order 7 is not in preparation");

        verifyNoInteractions(notificationGateway, orderTracePublisher);
    }

    @Test
    void shouldReturnTheOrderToInPreparationWithoutPinWhenTheSmsCannotBeSent() {
        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenClientWithPhone();
        when(orderRepository.updateIfStatus(any(Order.class), any(OrderStatus.class)))
                .thenAnswer(invocation -> Optional.of(invocation.getArgument(0)));
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.MESSAGING_SERVICE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        doThrow(failure).when(notificationGateway).sendSms(anyString(), anyString());

        assertThatThrownBy(() -> markOrderReadyUseCase.markOrderReady(ORDER_ID, EMPLOYEE_ID))
                .isSameAs(failure);

        verify(orderRepository).updateIfStatus(any(Order.class), eq(OrderStatus.IN_PREPARATION));
        verify(orderRepository).updateIfStatus(orderCaptor.capture(), eq(OrderStatus.READY));
        assertThat(orderCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(storedOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID));
        verifyNoInteractions(orderTracePublisher);
    }
}

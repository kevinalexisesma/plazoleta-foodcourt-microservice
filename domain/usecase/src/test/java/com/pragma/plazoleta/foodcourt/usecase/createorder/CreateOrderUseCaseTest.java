package com.pragma.plazoleta.foodcourt.usecase.createorder;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderDish;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    private static final Long CLIENT_ID = 20L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long FIRST_DISH_ID = 3L;
    private static final Long SECOND_DISH_ID = 4L;
    private static final Instant CREATED_AT = Instant.parse("2026-12-16T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private DishRepository dishRepository;

    @Mock
    private OrderTracePublisher orderTracePublisher;

    @InjectMocks
    private CreateOrderUseCase createOrderUseCase;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Captor
    private ArgumentCaptor<OrderTrace> traceCaptor;

    private static Order validOrder() {
        return Order.builder()
                .clientId(CLIENT_ID)
                .restaurantId(RESTAURANT_ID)
                .dishes(List.of(new OrderDish(FIRST_DISH_ID, 2), new OrderDish(SECOND_DISH_ID, 1)))
                .build();
    }

    private void givenRestaurantExists() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private void givenOrderInProgress(boolean exists) {
        when(orderRepository.existsByClientIdAndStatusIn(CLIENT_ID, OrderStatus.IN_PROGRESS_STATUSES))
                .thenReturn(exists);
    }

    private void givenAvailableDishes(Long... dishIds) {
        List<Dish> dishes = Stream.of(dishIds)
                .map(dishId -> Dish.builder().id(dishId).build())
                .toList();
        when(dishRepository.findActiveByRestaurantIdAndIds(
                RESTAURANT_ID, List.of(FIRST_DISH_ID, SECOND_DISH_ID))).thenReturn(dishes);
    }

    @Test
    void shouldReturnOrderSavedByRepository() {
        Order savedOrder = validOrder().toBuilder()
                .id(10L)
                .build();
        givenRestaurantExists();
        givenOrderInProgress(false);
        givenAvailableDishes(SECOND_DISH_ID, FIRST_DISH_ID);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = createOrderUseCase.createOrder(validOrder());

        assertThat(result).isSameAs(savedOrder);
    }

    @Test
    void shouldSaveNewOrderAsPendingWithTheCurrentDate() {
        Order request = validOrder().toBuilder()
                .id(99L)
                .status(OrderStatus.DELIVERED)
                .createdAt(Instant.EPOCH)
                .build();
        Instant before = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        givenRestaurantExists();
        givenOrderInProgress(false);
        givenAvailableDishes(FIRST_DISH_ID, SECOND_DISH_ID);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        createOrderUseCase.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order orderToSave = orderCaptor.getValue();
        assertThat(orderToSave.getId()).isNull();
        assertThat(orderToSave.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(orderToSave.getCreatedAt())
                .isBetween(before, Instant.now())
                .isEqualTo(orderToSave.getCreatedAt().truncatedTo(ChronoUnit.SECONDS));
        assertThat(orderToSave)
                .usingRecursiveComparison()
                .ignoringFields("id", "status", "createdAt")
                .isEqualTo(request);
    }

    @Test
    void shouldPublishTheCreationOfTheOrderAsItsFirstTrace() {
        Order savedOrder = validOrder().toBuilder()
                .id(10L)
                .status(OrderStatus.PENDING)
                .createdAt(CREATED_AT)
                .build();
        givenRestaurantExists();
        givenOrderInProgress(false);
        givenAvailableDishes(FIRST_DISH_ID, SECOND_DISH_ID);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        createOrderUseCase.createOrder(validOrder());

        verify(orderTracePublisher).publish(traceCaptor.capture());
        assertThat(traceCaptor.getValue())
                .usingRecursiveComparison()
                .isEqualTo(new OrderTrace(10L, RESTAURANT_ID, null, OrderStatus.PENDING, null, CREATED_AT));
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenOrderIsInvalid() {
        Order request = validOrder().toBuilder()
                .dishes(List.of())
                .build();

        assertThatThrownBy(() -> createOrderUseCase.createOrder(request))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("dishes is required");

        verifyNoInteractions(restaurantRepository, dishRepository, orderRepository, orderTracePublisher);
    }

    @Test
    void shouldThrowNotFoundAndNotSaveWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createOrderUseCase.createOrder(validOrder()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 1 does not exist");

        verifyNoInteractions(dishRepository, orderRepository, orderTracePublisher);
    }

    @Test
    void shouldThrowAndNotSaveWhenClientHasAnOrderInProgress() {
        givenRestaurantExists();
        givenOrderInProgress(true);

        assertThatThrownBy(() -> createOrderUseCase.createOrder(validOrder()))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("The client already has an order in progress");

        verifyNoInteractions(dishRepository, orderTracePublisher);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldThrowAndNotSaveWhenADishIsNotAvailable() {
        givenRestaurantExists();
        givenOrderInProgress(false);
        givenAvailableDishes(FIRST_DISH_ID);

        assertThatThrownBy(() -> createOrderUseCase.createOrder(validOrder()))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Dish 4 is not available in restaurant 1");

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderTracePublisher);
    }
}

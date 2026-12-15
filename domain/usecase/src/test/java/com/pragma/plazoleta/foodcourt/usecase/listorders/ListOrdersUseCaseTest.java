package com.pragma.plazoleta.foodcourt.usecase.listorders;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListOrdersUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final PageQuery PAGE_QUERY = new PageQuery(0, 5);

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ListOrdersUseCase listOrdersUseCase;

    @Test
    void shouldReturnTheOrdersOfTheRestaurantWithTheStatus() {
        Order storedOrder = Order.builder()
                .id(10L)
                .restaurantId(RESTAURANT_ID)
                .status(OrderStatus.PENDING)
                .build();
        PageResult<Order> storedPage = new PageResult<>(List.of(storedOrder), 1, 1);
        when(orderRepository.findByRestaurantIdAndStatus(RESTAURANT_ID, OrderStatus.PENDING, PAGE_QUERY))
                .thenReturn(storedPage);

        PageResult<Order> result = listOrdersUseCase.listOrders(RESTAURANT_ID, OrderStatus.PENDING, PAGE_QUERY);

        assertThat(result).isEqualTo(storedPage);
    }

    @Test
    void shouldRejectAMissingStatusWithoutQueryingTheOrders() {
        assertThatThrownBy(() -> listOrdersUseCase.listOrders(RESTAURANT_ID, null, PAGE_QUERY))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("status is required");

        verifyNoInteractions(orderRepository);
    }
}

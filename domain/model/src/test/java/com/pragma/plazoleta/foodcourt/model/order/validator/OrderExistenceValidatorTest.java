package com.pragma.plazoleta.foodcourt.model.order.validator;

import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderExistenceValidatorTest {

    private static final Long ORDER_ID = 7L;

    @Mock
    private OrderRepository orderRepository;

    @Test
    void shouldReturnTheOrderWhenItExists() {
        Order order = Order.builder()
                .id(ORDER_ID)
                .build();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        Order result = OrderExistenceValidator.validateExists(ORDER_ID, orderRepository);

        assertThat(result).isSameAs(order);
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> OrderExistenceValidator.validateExists(ORDER_ID, orderRepository))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Order 7 does not exist");
    }
}

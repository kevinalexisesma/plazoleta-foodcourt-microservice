package com.pragma.plazoleta.foodcourt.jpa.order;

import com.pragma.plazoleta.foodcourt.jpa.mapper.OrderDataMapper;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private static final String ORDER_IN_PROGRESS_CONSTRAINT = "uk_pedidos_cliente_en_proceso";

    private final OrderDataRepository orderDataRepository;

    @Override
    public Order save(Order order) {
        try {
            OrderData savedOrder = orderDataRepository.save(OrderDataMapper.toData(order));
            return OrderDataMapper.toDomain(savedOrder);
        } catch (DataIntegrityViolationException exception) {
            if (isOrderInProgressViolation(exception)) {
                throw new AlreadyExistsException(ErrorMessage.ORDER_IN_PROGRESS.format(), exception);
            }
            throw exception;
        }
    }

    @Override
    public boolean existsByClientIdAndStatusIn(Long clientId, Set<OrderStatus> statuses) {
        return orderDataRepository.existsByClientIdAndStatusIn(clientId, statuses);
    }

    private boolean isOrderInProgressViolation(DataIntegrityViolationException exception) {
        String detail = exception.getMostSpecificCause().getMessage();
        return detail != null && detail.contains(ORDER_IN_PROGRESS_CONSTRAINT);
    }
}

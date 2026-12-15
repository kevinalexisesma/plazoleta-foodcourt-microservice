package com.pragma.plazoleta.foodcourt.jpa.order;

import com.pragma.plazoleta.foodcourt.jpa.helper.ConstraintViolationHelper;
import com.pragma.plazoleta.foodcourt.jpa.mapper.OrderDataMapper;
import com.pragma.plazoleta.foodcourt.jpa.mapper.PageDataMapper;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private static final String ORDER_IN_PROGRESS_CONSTRAINT = "uk_pedidos_cliente_en_proceso";
    private static final Sort OLDEST_FIRST = Sort.by("createdAt", "id");

    private final OrderDataRepository orderDataRepository;

    @Override
    public Order save(Order order) {
        try {
            OrderData savedOrder = orderDataRepository.save(OrderDataMapper.toData(order));
            return OrderDataMapper.toDomain(savedOrder);
        } catch (DataIntegrityViolationException exception) {
            if (ConstraintViolationHelper.isUniqueViolation(exception, ORDER_IN_PROGRESS_CONSTRAINT)) {
                throw new AlreadyExistsException(ErrorMessage.ORDER_IN_PROGRESS.format(), exception);
            }
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderDataRepository.findById(id)
                .map(OrderDataMapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Order> updateIfStatus(Order order, OrderStatus expectedStatus) {
        int updatedOrders = orderDataRepository.updateIfStatus(
                order.getId(), expectedStatus, order.getStatus(), order.getEmployeeId(), order.getPin());
        return updatedOrders == 1 ? Optional.of(order) : Optional.empty();
    }

    @Override
    public boolean existsByClientIdAndStatusIn(Long clientId, Set<OrderStatus> statuses) {
        return orderDataRepository.existsByClientIdAndStatusIn(clientId, statuses);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, PageQuery pageQuery) {
        PageRequest pageRequest = PageDataMapper.toPageRequest(pageQuery, OLDEST_FIRST);
        Page<Order> orders = orderDataRepository.findByRestaurantIdAndStatus(restaurantId, status, pageRequest)
                .map(OrderDataMapper::toDomain);

        return PageDataMapper.toPageResult(orders);
    }
}

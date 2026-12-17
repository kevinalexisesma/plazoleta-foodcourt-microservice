package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.dto.DeliverOrderRequest;
import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import com.pragma.plazoleta.foodcourt.api.mapper.OrderEfficiencyRestMapper;
import com.pragma.plazoleta.foodcourt.api.mapper.OrderRestMapper;
import com.pragma.plazoleta.foodcourt.api.mapper.OrderTraceRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.OrderRouterRest;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.model.order.OrderStatus;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.usecase.assignorder.AssignOrderUseCase;
import com.pragma.plazoleta.foodcourt.usecase.cancelorder.CancelOrderUseCase;
import com.pragma.plazoleta.foodcourt.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.foodcourt.usecase.deliverorder.DeliverOrderUseCase;
import com.pragma.plazoleta.foodcourt.usecase.getorderefficiency.GetOrderEfficiencyUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listordertraces.ListOrderTracesUseCase;
import com.pragma.plazoleta.foodcourt.usecase.listorders.ListOrdersUseCase;
import com.pragma.plazoleta.foodcourt.usecase.markorderready.MarkOrderReadyUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderHandler {

    private static final String STATUS_VALUES = Arrays.stream(OrderStatus.values())
            .map(OrderStatus::name)
            .collect(Collectors.joining(", "));

    private final CreateOrderUseCase createOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final AssignOrderUseCase assignOrderUseCase;
    private final MarkOrderReadyUseCase markOrderReadyUseCase;
    private final DeliverOrderUseCase deliverOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ListOrderTracesUseCase listOrderTracesUseCase;
    private final GetOrderEfficiencyUseCase getOrderEfficiencyUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse createOrder(ServerRequest request) throws ServletException, IOException {
        Long clientId = AuthenticatedUserReader.readUserId(request);
        CreateOrderRequest createOrderRequest = requestBodyReader.readBody(request, CreateOrderRequest.class);
        Order savedOrder = createOrderUseCase.createOrder(OrderRestMapper.toDomain(clientId, createOrderRequest));

        return ServerResponse.status(HttpStatus.CREATED)
                .body(OrderRestMapper.toResponse(savedOrder));
    }

    public ServerResponse listOrders(ServerRequest request) {
        Long restaurantId = AuthenticatedUserReader.readRestaurantId(request);
        OrderStatus status = readStatus(request);
        PageQuery pageQuery = PageQueryReader.readPageQuery(request);
        PageResult<Order> orders = listOrdersUseCase.listOrders(restaurantId, status, pageQuery);

        return ServerResponse.ok()
                .body(OrderRestMapper.toPageResponse(orders, pageQuery));
    }

    public ServerResponse assignOrder(ServerRequest request) {
        Long employeeId = AuthenticatedUserReader.readUserId(request);
        Long restaurantId = AuthenticatedUserReader.readRestaurantId(request);
        Long orderId = PathVariableReader.readId(
                request, OrderRouterRest.ORDER_ID_VARIABLE, ApiErrorMessage.INVALID_ORDER_ID);
        Order assignedOrder = assignOrderUseCase.assignOrder(orderId, employeeId, restaurantId);

        return ServerResponse.ok()
                .body(OrderRestMapper.toResponse(assignedOrder));
    }

    public ServerResponse markOrderReady(ServerRequest request) {
        Long employeeId = AuthenticatedUserReader.readUserId(request);
        Long orderId = PathVariableReader.readId(
                request, OrderRouterRest.ORDER_ID_VARIABLE, ApiErrorMessage.INVALID_ORDER_ID);
        Order readyOrder = markOrderReadyUseCase.markOrderReady(orderId, employeeId);

        return ServerResponse.ok()
                .body(OrderRestMapper.toResponse(readyOrder));
    }

    public ServerResponse deliverOrder(ServerRequest request) throws ServletException, IOException {
        Long employeeId = AuthenticatedUserReader.readUserId(request);
        Long restaurantId = AuthenticatedUserReader.readRestaurantId(request);
        Long orderId = PathVariableReader.readId(
                request, OrderRouterRest.ORDER_ID_VARIABLE, ApiErrorMessage.INVALID_ORDER_ID);
        DeliverOrderRequest deliverOrderRequest = requestBodyReader.readBody(request, DeliverOrderRequest.class);
        Order deliveredOrder = deliverOrderUseCase.deliverOrder(
                orderId, deliverOrderRequest.pin(), employeeId, restaurantId);

        return ServerResponse.ok()
                .body(OrderRestMapper.toResponse(deliveredOrder));
    }

    public ServerResponse cancelOrder(ServerRequest request) {
        Long clientId = AuthenticatedUserReader.readUserId(request);
        Long orderId = PathVariableReader.readId(
                request, OrderRouterRest.ORDER_ID_VARIABLE, ApiErrorMessage.INVALID_ORDER_ID);
        Order cancelledOrder = cancelOrderUseCase.cancelOrder(orderId, clientId);

        return ServerResponse.ok()
                .body(OrderRestMapper.toResponse(cancelledOrder));
    }

    public ServerResponse listOrderTraces(ServerRequest request) {
        Long clientId = AuthenticatedUserReader.readUserId(request);
        Long orderId = PathVariableReader.readId(
                request, OrderRouterRest.ORDER_ID_VARIABLE, ApiErrorMessage.INVALID_ORDER_ID);
        List<OrderTrace> orderTraces = listOrderTracesUseCase.listOrderTraces(orderId, clientId);

        return ServerResponse.ok()
                .body(OrderTraceRestMapper.toResponse(orderTraces));
    }

    public ServerResponse getOrderEfficiency(ServerRequest request) {
        Long ownerId = AuthenticatedUserReader.readUserId(request);
        Long restaurantId = QueryParamReader.readId(
                request, OrderRouterRest.RESTAURANT_ID_PARAMETER, ApiErrorMessage.INVALID_RESTAURANT_ID);
        OrderEfficiency orderEfficiency = getOrderEfficiencyUseCase.getOrderEfficiency(restaurantId, ownerId);

        return ServerResponse.ok()
                .body(OrderEfficiencyRestMapper.toResponse(orderEfficiency));
    }

    private static OrderStatus readStatus(ServerRequest request) {
        try {
            return request.param(OrderRouterRest.STATUS_PARAMETER)
                    .map(OrderStatus::valueOf)
                    .orElse(null);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    ApiErrorMessage.INVALID_ORDER_STATUS.getMessage().formatted(STATUS_VALUES), exception);
        }
    }
}

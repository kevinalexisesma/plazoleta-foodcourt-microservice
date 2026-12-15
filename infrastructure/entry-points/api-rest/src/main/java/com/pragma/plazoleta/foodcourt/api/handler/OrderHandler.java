package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.dto.CreateOrderRequest;
import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import com.pragma.plazoleta.foodcourt.api.mapper.OrderRestMapper;
import com.pragma.plazoleta.foodcourt.api.router.OrderRouterRest;
import com.pragma.plazoleta.foodcourt.model.order.Order;
import com.pragma.plazoleta.foodcourt.usecase.createorder.CreateOrderUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OrderHandler {

    private final CreateOrderUseCase createOrderUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse createOrder(ServerRequest request) throws ServletException, IOException {
        Long clientId = AuthenticatedUserReader.readUserId(request);
        Long restaurantId = PathVariableReader.readId(
                request, OrderRouterRest.RESTAURANT_ID_VARIABLE, ApiErrorMessage.INVALID_RESTAURANT_ID);
        CreateOrderRequest createOrderRequest = requestBodyReader.readBody(request, CreateOrderRequest.class);
        Order savedOrder = createOrderUseCase.createOrder(
                OrderRestMapper.toDomain(clientId, restaurantId, createOrderRequest));

        return ServerResponse.status(HttpStatus.CREATED)
                .body(OrderRestMapper.toResponse(savedOrder));
    }
}

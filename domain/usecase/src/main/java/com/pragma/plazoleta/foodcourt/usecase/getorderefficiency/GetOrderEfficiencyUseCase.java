package com.pragma.plazoleta.foodcourt.usecase.getorderefficiency;

import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTraceGateway;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetOrderEfficiencyUseCase {

    private final RestaurantRepository restaurantRepository;
    private final OrderTraceGateway orderTraceGateway;

    public OrderEfficiency getOrderEfficiency(Long restaurantId, Long ownerId) {
        RequiredFieldValidator.validateRequired("restaurantId", restaurantId);
        RestaurantOwnershipValidator.validateOwnership(restaurantId, ownerId, restaurantRepository);

        return orderTraceGateway.findEfficiencyByRestaurantId(restaurantId);
    }
}

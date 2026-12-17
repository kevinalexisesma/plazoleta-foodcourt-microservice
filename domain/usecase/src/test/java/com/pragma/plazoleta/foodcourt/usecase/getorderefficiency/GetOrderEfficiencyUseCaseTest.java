package com.pragma.plazoleta.foodcourt.usecase.getorderefficiency;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.exception.NotFoundException;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.EmployeeEfficiency;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderDuration;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTraceGateway;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderEfficiencyUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long OWNER_ID = 5L;
    private static final Long OTHER_OWNER_ID = 6L;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private OrderTraceGateway orderTraceGateway;

    @InjectMocks
    private GetOrderEfficiencyUseCase getOrderEfficiencyUseCase;

    private void givenRestaurantOfTheOwner() {
        Restaurant restaurant = Restaurant.builder()
                .id(RESTAURANT_ID)
                .ownerId(OWNER_ID)
                .build();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    @Test
    void shouldReturnTheEfficiencyOfTheOwnerRestaurant() {
        givenRestaurantOfTheOwner();
        Duration duration = Duration.ofMinutes(20);
        OrderEfficiency efficiency = new OrderEfficiency(
                List.of(new OrderDuration(7L, 20L, Instant.parse("2026-12-16T10:00:00Z"),
                        Instant.parse("2026-12-16T10:20:00Z"), duration)),
                List.of(new EmployeeEfficiency(20L, 1, duration)));
        when(orderTraceGateway.findEfficiencyByRestaurantId(RESTAURANT_ID)).thenReturn(efficiency);

        OrderEfficiency result = getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID, OWNER_ID);

        assertThat(result).isSameAs(efficiency);
    }

    @Test
    void shouldRejectAMissingRestaurantId() {
        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(null, OWNER_ID))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("restaurantId is required");

        verifyNoInteractions(restaurantRepository, orderTraceGateway);
    }

    @Test
    void shouldRejectARestaurantThatDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID, OWNER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Restaurant 1 does not exist");

        verifyNoInteractions(orderTraceGateway);
    }

    @Test
    void shouldRejectAnOwnerOfAnotherRestaurant() {
        givenRestaurantOfTheOwner();

        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID, OTHER_OWNER_ID))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 6 is not the owner of restaurant 1");

        verifyNoInteractions(orderTraceGateway);
    }

    @Test
    void shouldPropagateTheFailureOfTheTraceabilityService() {
        givenRestaurantOfTheOwner();
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.TRACEABILITY_SERVICE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        when(orderTraceGateway.findEfficiencyByRestaurantId(RESTAURANT_ID)).thenThrow(failure);

        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID, OWNER_ID))
                .isSameAs(failure);
    }
}

package com.pragma.plazoleta.foodcourt.consumer.traceability;

import com.pragma.plazoleta.foodcourt.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.foodcourt.consumer.mapper.OrderEfficiencyResponseMapper;
import com.pragma.plazoleta.foodcourt.consumer.mapper.OrderTraceResponseMapper;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTraceGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.stream.Stream;

@Component
public class TraceabilityRestConsumer implements OrderTraceGateway {

    private static final String ORDER_ID_QUERY = "?orderId={orderId}";
    private static final String EFFICIENCY_BY_RESTAURANT = "/efficiency?restaurantId={restaurantId}";
    private static final ParameterizedTypeReference<List<OrderTraceResponse>> TRACE_LIST =
            new ParameterizedTypeReference<>() {};

    private final RestClient traceabilityRestClient;
    private final String tracesPath;

    public TraceabilityRestConsumer(
            @Qualifier(RestConsumerConfig.TRACEABILITY_REST_CLIENT) RestClient traceabilityRestClient,
            @Value("${adapter.traceability.traces-path}") String tracesPath) {
        this.traceabilityRestClient = traceabilityRestClient;
        this.tracesPath = tracesPath;
    }

    @Override
    public List<OrderTrace> findByOrderId(Long orderId) {
        try {
            List<OrderTraceResponse> traces = traceabilityRestClient.get()
                    .uri(tracesPath + ORDER_ID_QUERY, orderId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(TRACE_LIST);
            return Stream.ofNullable(traces)
                    .flatMap(List::stream)
                    .map(OrderTraceResponseMapper::toDomain)
                    .toList();
        } catch (RestClientException exception) {
            throw traceabilityUnavailable(exception);
        }
    }

    @Override
    public OrderEfficiency findEfficiencyByRestaurantId(Long restaurantId) {
        try {
            OrderEfficiencyResponse efficiency = traceabilityRestClient.get()
                    .uri(tracesPath + EFFICIENCY_BY_RESTAURANT, restaurantId)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(OrderEfficiencyResponse.class);
            return OrderEfficiencyResponseMapper.toDomain(efficiency);
        } catch (RestClientException exception) {
            throw traceabilityUnavailable(exception);
        }
    }

    private static ExternalServiceException traceabilityUnavailable(RestClientException exception) {
        return new ExternalServiceException(ErrorMessage.TRACEABILITY_SERVICE_UNAVAILABLE.format(), exception);
    }
}

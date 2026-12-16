package com.pragma.plazoleta.foodcourt.sqs.sender;

import com.pragma.plazoleta.foodcourt.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.foodcourt.model.ordertrace.gateways.OrderTracePublisher;
import com.pragma.plazoleta.foodcourt.sqs.sender.mapper.OrderTraceMessageMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
public class OrderTraceSqsPublisher implements OrderTracePublisher {

    private final SqsClient sqsClient;
    private final JsonMapper jsonMapper;
    private final String tracesQueueUrl;

    public OrderTraceSqsPublisher(SqsClient sqsClient,
                                  JsonMapper jsonMapper,
                                  @Value("${adapter.sqs.traces-queue-url}") String tracesQueueUrl) {
        this.sqsClient = sqsClient;
        this.jsonMapper = jsonMapper;
        this.tracesQueueUrl = tracesQueueUrl;
    }

    @Override
    public void publish(OrderTrace orderTrace) {
        SendMessageRequest sendMessageRequest = SendMessageRequest.builder()
                .queueUrl(tracesQueueUrl)
                .messageBody(jsonMapper.writeValueAsString(OrderTraceMessageMapper.toMessage(orderTrace)))
                .build();
        try {
            sqsClient.sendMessage(sendMessageRequest);
        } catch (SdkException exception) {
            log.error("Could not publish the change of order {} to {}",
                    orderTrace.getOrderId(), orderTrace.getNewStatus(), exception);
        }
    }
}

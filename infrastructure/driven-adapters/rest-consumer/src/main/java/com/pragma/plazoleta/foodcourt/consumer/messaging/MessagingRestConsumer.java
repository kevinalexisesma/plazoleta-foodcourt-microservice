package com.pragma.plazoleta.foodcourt.consumer.messaging;

import com.pragma.plazoleta.foodcourt.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.exception.ExternalServiceException;
import com.pragma.plazoleta.foodcourt.model.notification.gateways.NotificationGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MessagingRestConsumer implements NotificationGateway {

    private final RestClient messagingRestClient;
    private final String smsPath;

    public MessagingRestConsumer(@Qualifier(RestConsumerConfig.MESSAGING_REST_CLIENT) RestClient messagingRestClient,
                                 @Value("${adapter.messaging.sms-path}") String smsPath) {
        this.messagingRestClient = messagingRestClient;
        this.smsPath = smsPath;
    }

    @Override
    public void sendSms(String phoneNumber, String message) {
        try {
            messagingRestClient.post()
                    .uri(smsPath)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new SmsRequest(phoneNumber, message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new ExternalServiceException(ErrorMessage.MESSAGING_SERVICE_UNAVAILABLE.format(), exception);
        }
    }
}

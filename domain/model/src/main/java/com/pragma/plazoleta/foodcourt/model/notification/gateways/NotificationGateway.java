package com.pragma.plazoleta.foodcourt.model.notification.gateways;

public interface NotificationGateway {

    void sendSms(String phoneNumber, String message);
}

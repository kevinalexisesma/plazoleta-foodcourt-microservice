package com.pragma.plazoleta.foodcourt.model.notification;

public enum NotificationMessage {

    ORDER_READY("Your order %s is ready. Your pickup PIN is %s");

    private final String template;

    NotificationMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}

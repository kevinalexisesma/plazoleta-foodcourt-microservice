package com.pragma.plazoleta.foodcourt.model.order;

import java.security.SecureRandom;

public final class OrderPinGenerator {

    private static final int PIN_UPPER_BOUND = 1_000_000;
    private static final String PIN_FORMAT = "%06d";
    private static final SecureRandom RANDOM = new SecureRandom();

    private OrderPinGenerator() {
    }

    public static String generate() {
        return PIN_FORMAT.formatted(RANDOM.nextInt(PIN_UPPER_BOUND));
    }
}

package com.pragma.plazoleta.foodcourt.model.exception;

public class InvalidStatusChangeException extends DomainException {

    public InvalidStatusChangeException(String message) {
        super(message);
    }
}

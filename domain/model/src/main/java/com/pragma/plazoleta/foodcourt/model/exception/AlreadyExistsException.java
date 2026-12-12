package com.pragma.plazoleta.foodcourt.model.exception;

public class AlreadyExistsException extends DomainException {

    public AlreadyExistsException(String message) {
        super(message);
    }

    public AlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}

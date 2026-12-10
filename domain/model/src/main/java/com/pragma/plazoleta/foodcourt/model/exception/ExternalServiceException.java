package com.pragma.plazoleta.foodcourt.model.exception;

public class ExternalServiceException extends DomainException {

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

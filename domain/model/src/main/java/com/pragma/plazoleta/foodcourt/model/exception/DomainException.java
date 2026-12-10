package com.pragma.plazoleta.foodcourt.model.exception;

public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
package com.paycore.ms_orders.domain.exception;

public class InvalidOrderException extends OrderDomainException {

    public InvalidOrderException(String message) {
        super(message);
    }
}

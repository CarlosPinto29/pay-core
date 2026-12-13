package com.paycore.ms_orders.domain.exception;

public class PaymentServiceException extends OrderDomainException {

    public PaymentServiceException(String message) {
        super(message);
    }

    public PaymentServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

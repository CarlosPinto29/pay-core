package com.paycore.ms_payments.domain.exception;

public class PaymentGatewayException extends PaymentDomainException {

    public PaymentGatewayException(String message) {
        super(message);
    }

    public PaymentGatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}

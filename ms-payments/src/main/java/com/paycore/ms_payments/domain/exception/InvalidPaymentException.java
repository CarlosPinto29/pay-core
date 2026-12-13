package com.paycore.ms_payments.domain.exception;

public class InvalidPaymentException extends PaymentDomainException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}

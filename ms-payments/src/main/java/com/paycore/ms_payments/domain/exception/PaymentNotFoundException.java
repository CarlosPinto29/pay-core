package com.paycore.ms_payments.domain.exception;

public class PaymentNotFoundException extends PaymentDomainException {

    public PaymentNotFoundException(String message) {
        super(message);
    }
}

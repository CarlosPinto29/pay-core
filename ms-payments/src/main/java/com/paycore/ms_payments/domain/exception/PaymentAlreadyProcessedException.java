package com.paycore.ms_payments.domain.exception;

public class PaymentAlreadyProcessedException extends PaymentDomainException {

    public PaymentAlreadyProcessedException(String message) {
        super(message);
    }
}

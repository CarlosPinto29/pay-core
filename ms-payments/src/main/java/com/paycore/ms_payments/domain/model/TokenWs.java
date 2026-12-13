package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

public record TokenWs(String value) {

    public TokenWs {
        if (value == null || value.isBlank()) {
            throw new InvalidPaymentException("El token_ws es obligatorio");
        }
    }

    public static TokenWs of(String value) {
        return new TokenWs(value);
    }

    @Override
    public String toString() {
        return value;
    }
}

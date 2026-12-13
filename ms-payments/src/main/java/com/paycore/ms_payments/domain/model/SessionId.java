package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

public record SessionId(String value) {

    private static final int MAX_LENGTH = 61;

    public SessionId {
        if (value == null || value.isBlank()) {
            throw new InvalidPaymentException("El session_id es obligatorio");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidPaymentException("session_id no puede superar " + MAX_LENGTH + " caracteres");
        }
    }

    public static SessionId of(String value) {
        return new SessionId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}

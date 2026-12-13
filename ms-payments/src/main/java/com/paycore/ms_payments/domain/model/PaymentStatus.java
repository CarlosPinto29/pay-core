package com.paycore.ms_payments.domain.model;

public enum PaymentStatus {

    PENDING,
    AUTHORIZED,
    FAILED,
    REVERSED,
    TIMEOUT;

    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isAuthorized() {
        return this == AUTHORIZED;
    }

    public boolean isTerminal() {
        return this == FAILED || this == REVERSED || this == TIMEOUT;
    }
}

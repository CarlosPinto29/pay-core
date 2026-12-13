package com.paycore.ms_orders.domain.model;

public enum OrderStatus {

    CREATED,
    PAYMENT_PENDING,
    PAID,
    FAILED,
    CANCELLED;

    public boolean isPaid() {
        return this == PAID;
    }
}

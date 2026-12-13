package com.paycore.ms_orders.domain.ports.out;

public record PaymentOrderRequest(
        String buyOrder,
        String sessionId,
        long amount,
        String returnUrl) {
}

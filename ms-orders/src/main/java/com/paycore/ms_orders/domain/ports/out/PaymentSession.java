package com.paycore.ms_orders.domain.ports.out;

public record PaymentSession(
        String tokenWs,
        String redirectUrl) {
}

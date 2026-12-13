package com.paycore.ms_orders.domain.ports.out;

import java.math.BigDecimal;

public record PaymentStatusResult(
        String buyOrder,
        String status,
        String paymentType,
        String authorizationCode,
        Integer responseCode,
        BigDecimal amount,
        String cardNumber) {
}

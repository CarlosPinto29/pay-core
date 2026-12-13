package com.paycore.ms_payments.domain.model;

import java.time.LocalDateTime;

public record PaymentAuthorization(
        String authorizationCode,
        PaymentType paymentType,
        Integer installmentsNumber,
        Money installmentsAmount,
        CardNumber cardNumber,
        Integer responseCode,
        LocalDateTime transactionDate) {
}

package com.paycore.ms_payments.domain.ports.out;

import com.paycore.ms_payments.domain.model.Money;

import java.time.LocalDateTime;

public record WebpayTransactionResult(
        String authorizationCode,
        String paymentTypeCode,
        Integer installmentsNumber,
        Money installmentsAmount,
        String cardNumber,
        Integer responseCode,
        LocalDateTime transactionDate,
        boolean approved) {
}

package com.paycore.ms_payments.infrastructure.adapters.in.web;

import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.infrastructure.adapters.in.web.dto.PaymentResponse;

public final class PaymentWebMapper {

    private PaymentWebMapper() {
    }

    public static PaymentResponse toResponse(PaymentTransaction transaction) {
        return new PaymentResponse(
                transaction.getBuyOrder().value(),
                transaction.getSessionId().value(),
                transaction.getTokenWs() != null ? transaction.getTokenWs().value() : null,
                transaction.getRedirectUrl(),
                transaction.getAmount().amount(),
                transaction.getStatus().name(),
                transaction.getPaymentType() != null ? transaction.getPaymentType().name() : null,
                transaction.getAuthorizationCode(),
                transaction.getInstallmentsNumber(),
                transaction.getInstallmentsAmount() != null ? transaction.getInstallmentsAmount().amount() : null,
                transaction.getCardNumber() != null ? transaction.getCardNumber().lastFourDigits() : null,
                transaction.getResponseCode(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt());
    }
}

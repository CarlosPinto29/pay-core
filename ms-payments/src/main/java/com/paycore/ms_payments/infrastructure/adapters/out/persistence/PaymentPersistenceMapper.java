package com.paycore.ms_payments.infrastructure.adapters.out.persistence;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.CardNumber;
import com.paycore.ms_payments.domain.model.Money;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.SessionId;
import com.paycore.ms_payments.domain.model.TokenWs;

public final class PaymentPersistenceMapper {

    private PaymentPersistenceMapper() {
    }

    public static PaymentJpaEntity toEntity(PaymentTransaction transaction) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(transaction.getId());
        entity.setBuyOrder(transaction.getBuyOrder().value());
        entity.setSessionId(transaction.getSessionId().value());
        entity.setAmount(transaction.getAmount().amount());
        entity.setReturnUrl(transaction.getReturnUrl());
        entity.setTokenWs(transaction.getTokenWs() != null ? transaction.getTokenWs().value() : null);
        entity.setRedirectUrl(transaction.getRedirectUrl());
        entity.setStatus(transaction.getStatus());
        entity.setPaymentType(transaction.getPaymentType());
        entity.setAuthorizationCode(transaction.getAuthorizationCode());
        entity.setInstallmentsNumber(transaction.getInstallmentsNumber());
        entity.setInstallmentsAmount(
                transaction.getInstallmentsAmount() != null ? transaction.getInstallmentsAmount().amount() : null);
        entity.setCardNumber(
                transaction.getCardNumber() != null ? transaction.getCardNumber().lastFourDigits() : null);
        entity.setResponseCode(transaction.getResponseCode());
        entity.setTransactionDate(transaction.getTransactionDate());
        entity.setCreatedAt(transaction.getCreatedAt());
        entity.setUpdatedAt(transaction.getUpdatedAt());
        return entity;
    }

    public static PaymentTransaction toDomain(PaymentJpaEntity entity) {
        return PaymentTransaction.rehydrate(
                entity.getId(),
                BuyOrder.of(entity.getBuyOrder()),
                SessionId.of(entity.getSessionId()),
                Money.clp(entity.getAmount()),
                entity.getReturnUrl(),
                entity.getTokenWs() != null ? TokenWs.of(entity.getTokenWs()) : null,
                entity.getRedirectUrl(),
                entity.getStatus(),
                entity.getPaymentType(),
                entity.getAuthorizationCode(),
                entity.getInstallmentsNumber(),
                entity.getInstallmentsAmount() != null ? Money.clp(entity.getInstallmentsAmount()) : null,
                entity.getCardNumber() != null ? CardNumber.ofLastFour(entity.getCardNumber()) : null,
                entity.getResponseCode(),
                entity.getTransactionDate(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}

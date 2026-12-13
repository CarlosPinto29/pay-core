package com.paycore.ms_payments.infrastructure.adapters.out.persistence;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.CardNumber;
import com.paycore.ms_payments.domain.model.Money;
import com.paycore.ms_payments.domain.model.PaymentAuthorization;
import com.paycore.ms_payments.domain.model.PaymentStatus;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.PaymentType;
import com.paycore.ms_payments.domain.model.SessionId;
import com.paycore.ms_payments.domain.model.TokenWs;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PaymentPersistenceMapperTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Test
    void toEntityAndBackPreservesData() {
        PaymentTransaction transaction = PaymentTransaction.create(
                BuyOrder.of("ORDER1"), SessionId.of("SESSION1"), Money.clp(15000), "https://shop/return", NOW);
        transaction.attachRedirectSession(TokenWs.of("tok-1"), "https://webpay/redirect", NOW);
        transaction.authorize(new PaymentAuthorization("AUTH01", PaymentType.CREDITO_CUOTAS, 3,
                Money.clp(5000), CardNumber.ofLastFour("6623"), 0, NOW), NOW);
        transaction.assignId(99L);

        PaymentJpaEntity entity = PaymentPersistenceMapper.toEntity(transaction);
        assertEquals(99L, entity.getId());
        assertEquals("ORDER1", entity.getBuyOrder());
        assertEquals("tok-1", entity.getTokenWs());
        assertEquals(PaymentStatus.AUTHORIZED, entity.getStatus());
        assertEquals(PaymentType.CREDITO_CUOTAS, entity.getPaymentType());
        assertEquals("6623", entity.getCardNumber());

        PaymentTransaction restored = PaymentPersistenceMapper.toDomain(entity);
        assertEquals(99L, restored.getId());
        assertEquals("ORDER1", restored.getBuyOrder().value());
        assertEquals("tok-1", restored.getTokenWs().value());
        assertEquals(PaymentStatus.AUTHORIZED, restored.getStatus());
        assertEquals("6623", restored.getCardNumber().lastFourDigits());
        assertEquals(15000L, restored.getAmount().amount().longValue());
    }

    @Test
    void pendingWithoutTokenMapsNulls() {
        PaymentTransaction transaction = PaymentTransaction.create(
                BuyOrder.of("ORDER2"), SessionId.of("S2"), Money.clp(1000), "https://shop/return", NOW);

        PaymentJpaEntity entity = PaymentPersistenceMapper.toEntity(transaction);
        assertNull(entity.getTokenWs());
        assertNull(entity.getCardNumber());

        PaymentTransaction restored = PaymentPersistenceMapper.toDomain(entity);
        assertEquals(PaymentStatus.PENDING, restored.getStatus());
        assertNull(restored.getTokenWs());
        assertNull(restored.getCardNumber());
    }
}

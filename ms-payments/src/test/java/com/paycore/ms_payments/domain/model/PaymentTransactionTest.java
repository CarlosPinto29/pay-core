package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import com.paycore.ms_payments.domain.exception.PaymentAlreadyProcessedException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentTransactionTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0);
    private static final Duration TTL = Duration.ofMinutes(30);

    private PaymentTransaction newTransaction() {
        return PaymentTransaction.create(
                BuyOrder.of("ORDER123"),
                SessionId.of("SESSION123"),
                Money.clp(15000),
                "https://shop.example/return",
                NOW);
    }

    private PaymentAuthorization authorization() {
        return new PaymentAuthorization(
                "AUTH01", PaymentType.CREDITO_CUOTAS, 3, Money.clp(5000),
                CardNumber.ofLastFour("6623"), 0, NOW.plusMinutes(2));
    }

    @Test
    void createStartsInPendingWithoutToken() {
        PaymentTransaction transaction = newTransaction();
        assertEquals(PaymentStatus.PENDING, transaction.getStatus());
        assertNull(transaction.getTokenWs());
        assertNull(transaction.getRedirectUrl());
        assertEquals(NOW, transaction.getCreatedAt());
    }

    @Test
    void attachRedirectSessionSetsTokenAndUrl() {
        PaymentTransaction transaction = newTransaction();
        transaction.attachRedirectSession(TokenWs.of("tok-1"), "https://webpay/redirect", NOW.plusMinutes(1));
        assertEquals("tok-1", transaction.getTokenWs().value());
        assertEquals("https://webpay/redirect", transaction.getRedirectUrl());
        assertEquals(NOW.plusMinutes(1), transaction.getUpdatedAt());
    }

    @Test
    void authorizeTransitionsToAuthorized() {
        PaymentTransaction transaction = newTransaction();
        transaction.attachRedirectSession(TokenWs.of("tok-1"), "https://webpay/redirect", NOW);
        transaction.authorize(authorization(), NOW.plusMinutes(2));

        assertEquals(PaymentStatus.AUTHORIZED, transaction.getStatus());
        assertEquals("AUTH01", transaction.getAuthorizationCode());
        assertEquals(PaymentType.CREDITO_CUOTAS, transaction.getPaymentType());
        assertEquals("6623", transaction.getCardNumber().lastFourDigits());
        assertEquals(3, transaction.getInstallmentsNumber());
    }

    @Test
    void rejectTransitionsToFailed() {
        PaymentTransaction transaction = newTransaction();
        transaction.reject(-1, NOW);
        assertEquals(PaymentStatus.FAILED, transaction.getStatus());
        assertEquals(-1, transaction.getResponseCode());
    }

    @Test
    void markTimeoutTransitionsToTimeout() {
        PaymentTransaction transaction = newTransaction();
        transaction.markTimeout(NOW.plusMinutes(31));
        assertEquals(PaymentStatus.TIMEOUT, transaction.getStatus());
    }

    @Test
    void reverseRequiresAuthorizedState() {
        PaymentTransaction transaction = newTransaction();
        assertThrows(PaymentAlreadyProcessedException.class, () -> transaction.reverse(NOW));
    }

    @Test
    void cannotAuthorizeTwice() {
        PaymentTransaction transaction = newTransaction();
        transaction.authorize(authorization(), NOW);
        assertThrows(PaymentAlreadyProcessedException.class,
                () -> transaction.authorize(authorization(), NOW));
    }

    @Test
    void reusableSessionWithinTtlWhenTokenPresent() {
        PaymentTransaction transaction = newTransaction();
        transaction.attachRedirectSession(TokenWs.of("tok-1"), "https://webpay/redirect", NOW);

        assertTrue(transaction.isReusableSession(NOW.plusMinutes(10), TTL));
        assertFalse(transaction.isReusableSession(NOW.plusMinutes(31), TTL));
    }

    @Test
    void pendingWithoutTokenIsNotReusable() {
        PaymentTransaction transaction = newTransaction();
        assertFalse(transaction.isReusableSession(NOW.plusMinutes(1), TTL));
        assertFalse(transaction.isExpiredPending(NOW.plusMinutes(1), TTL));
        assertTrue(transaction.isExpiredPending(NOW.plusMinutes(31), TTL));
    }

    @Test
    void createWithBlankReturnUrlFails() {
        assertThrows(InvalidPaymentException.class, () -> PaymentTransaction.create(
                BuyOrder.of("ORDER123"), SessionId.of("SESSION123"), Money.clp(1000), "  ", NOW));
    }
}

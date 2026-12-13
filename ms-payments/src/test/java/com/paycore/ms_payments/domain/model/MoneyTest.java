package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void acceptsPositiveAmount() {
        assertEquals(BigDecimal.valueOf(1000), Money.clp(1000).amount());
    }

    @Test
    void rejectsZeroOrNegative() {
        assertThrows(InvalidPaymentException.class, () -> Money.clp(0));
        assertThrows(InvalidPaymentException.class, () -> Money.clp(-5));
    }

    @Test
    void rejectsFractionalAmount() {
        assertThrows(InvalidPaymentException.class, () -> Money.clp(new BigDecimal("10.50")));
    }

    @Test
    void addsAmounts() {
        assertEquals(3000L, Money.clp(1000).add(Money.clp(2000)).amount().longValue());
    }
}

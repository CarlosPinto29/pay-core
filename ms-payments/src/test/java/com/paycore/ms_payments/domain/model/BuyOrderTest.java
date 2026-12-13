package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BuyOrderTest {

    @Test
    void acceptsAlphanumericValue() {
        assertEquals("ABC123", BuyOrder.of("ABC123").value());
    }

    @Test
    void rejectsBlankValue() {
        assertThrows(InvalidPaymentException.class, () -> BuyOrder.of(""));
        assertThrows(InvalidPaymentException.class, () -> BuyOrder.of(null));
    }

    @Test
    void rejectsTooLongValue() {
        assertThrows(InvalidPaymentException.class, () -> BuyOrder.of("A".repeat(27)));
    }

    @Test
    void rejectsNonAlphanumericValue() {
        assertThrows(InvalidPaymentException.class, () -> BuyOrder.of("AB-12"));
    }
}

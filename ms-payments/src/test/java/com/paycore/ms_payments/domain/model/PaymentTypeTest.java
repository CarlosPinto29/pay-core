package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTypeTest {

    @Test
    void mapsKnownCodes() {
        assertEquals(PaymentType.DEBITO, PaymentType.fromCode("VD"));
        assertEquals(PaymentType.CREDITO, PaymentType.fromCode("VN"));
        assertEquals(PaymentType.CREDITO_CUOTAS, PaymentType.fromCode("vc"));
        assertEquals(PaymentType.SIN_INTERES_3_CUOTAS, PaymentType.fromCode("SI"));
        assertEquals(PaymentType.SIN_INTERES_2_CUOTAS, PaymentType.fromCode("S2"));
        assertEquals(PaymentType.SIN_INTERES_NO_CONCILIADA, PaymentType.fromCode("NC"));
    }

    @Test
    void returnsNullForNullCode() {
        assertNull(PaymentType.fromCode(null));
    }

    @Test
    void throwsForUnknownCode() {
        assertThrows(InvalidPaymentException.class, () -> PaymentType.fromCode("XX"));
    }
}

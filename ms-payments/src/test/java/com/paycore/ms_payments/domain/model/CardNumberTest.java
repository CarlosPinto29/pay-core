package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardNumberTest {

    @Test
    void extractsLastFourDigitsFromFullNumber() {
        assertEquals("6623", CardNumber.fromFullNumber("4509-9123-4567-6623").lastFourDigits());
    }

    @Test
    void keepsLastFourWhenAlreadyMasked() {
        assertEquals("1234", CardNumber.fromFullNumber("1234").lastFourDigits());
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(InvalidPaymentException.class, () -> CardNumber.fromFullNumber("12"));
        assertThrows(InvalidPaymentException.class, () -> CardNumber.fromFullNumber(null));
        assertThrows(InvalidPaymentException.class, () -> CardNumber.ofLastFour("12"));
    }
}

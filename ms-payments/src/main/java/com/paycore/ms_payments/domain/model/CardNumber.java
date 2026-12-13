package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

import java.util.regex.Pattern;

public record CardNumber(String lastFourDigits) {

    private static final Pattern FOUR_DIGITS = Pattern.compile("\\d{4}");

    public CardNumber {
        if (lastFourDigits == null || !FOUR_DIGITS.matcher(lastFourDigits).matches()) {
            throw new InvalidPaymentException("El numero de tarjeta debe exponer exactamente 4 digitos");
        }
    }

    public static CardNumber fromFullNumber(String fullNumber) {
        if (fullNumber == null || fullNumber.isBlank()) {
            throw new InvalidPaymentException("El numero de tarjeta esta vacio");
        }
        String digits = fullNumber.replaceAll("\\D", "");
        if (digits.length() < 4) {
            throw new InvalidPaymentException("El numero de tarjeta es invalido");
        }
        return new CardNumber(digits.substring(digits.length() - 4));
    }

    public static CardNumber ofLastFour(String lastFourDigits) {
        return new CardNumber(lastFourDigits);
    }
}

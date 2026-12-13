package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

import java.util.regex.Pattern;

public record BuyOrder(String value) {

    private static final int MAX_LENGTH = 26;
    private static final Pattern ALLOWED = Pattern.compile("[A-Za-z0-9]+");

    public BuyOrder {
        if (value == null || value.isBlank()) {
            throw new InvalidPaymentException("La orden de compra (buy_order) es obligatoria");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidPaymentException("buy_order no puede superar " + MAX_LENGTH + " caracteres");
        }
        if (!ALLOWED.matcher(value).matches()) {
            throw new InvalidPaymentException("buy_order solo admite caracteres alfanumericos");
        }
    }

    public static BuyOrder of(String value) {
        return new BuyOrder(value);
    }

    @Override
    public String toString() {
        return value;
    }
}

package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) {

    public Money {
        Objects.requireNonNull(amount, "El monto es obligatorio");
        if (amount.signum() <= 0) {
            throw new InvalidPaymentException("El monto debe ser mayor que cero");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new InvalidPaymentException("El monto en CLP debe ser un valor entero");
        }
        amount = amount.setScale(0, RoundingMode.UNNECESSARY);
    }

    public static Money clp(BigDecimal amount) {
        return new Money(amount);
    }

    public static Money clp(long amount) {
        return new Money(BigDecimal.valueOf(amount));
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, "El monto a sumar es obligatorio");
        return new Money(this.amount.add(other.amount));
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}

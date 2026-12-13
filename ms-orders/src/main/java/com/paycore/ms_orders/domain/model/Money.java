package com.paycore.ms_orders.domain.model;

import com.paycore.ms_orders.domain.exception.InvalidOrderException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) {

    public Money {
        Objects.requireNonNull(amount, "El monto es obligatorio");
        if (amount.signum() < 0) {
            throw new InvalidOrderException("El monto no puede ser negativo");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new InvalidOrderException("El monto en CLP debe ser un valor entero");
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

    public Money multiply(int factor) {
        if (factor <= 0) {
            throw new InvalidOrderException("El factor de multiplicacion debe ser mayor que cero");
        }
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)));
    }

    public long asLong() {
        return amount.longValueExact();
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}

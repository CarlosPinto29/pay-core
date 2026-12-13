package com.paycore.ms_orders.domain.model;

import com.paycore.ms_orders.domain.exception.InvalidOrderException;

public record OrderItem(String name, int quantity, Money unitPrice) {

    public OrderItem {
        if (name == null || name.isBlank()) {
            throw new InvalidOrderException("El nombre del item es obligatorio");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("La cantidad del item debe ser mayor que cero");
        }
        if (unitPrice == null || unitPrice.amount().signum() <= 0) {
            throw new InvalidOrderException("El precio unitario debe ser mayor que cero");
        }
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}

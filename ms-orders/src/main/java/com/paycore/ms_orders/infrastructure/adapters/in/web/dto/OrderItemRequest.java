package com.paycore.ms_orders.infrastructure.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank(message = "El nombre del item es obligatorio") String name,
        @Positive(message = "La cantidad debe ser mayor que cero") int quantity,
        @NotNull(message = "El precio unitario es obligatorio")
        @Positive(message = "El precio unitario debe ser mayor que cero") BigDecimal unitPrice) {
}

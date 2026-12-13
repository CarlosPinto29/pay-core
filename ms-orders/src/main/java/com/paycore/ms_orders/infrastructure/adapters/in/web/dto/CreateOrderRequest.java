package com.paycore.ms_orders.infrastructure.adapters.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio") String customerName,
        @NotEmpty(message = "La orden debe tener al menos un item")
        @Valid List<OrderItemRequest> items) {
}

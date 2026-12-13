package com.paycore.ms_orders.infrastructure.adapters.in.web.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String name,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal) {
}

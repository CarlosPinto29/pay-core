package com.paycore.ms_orders.infrastructure.adapters.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        String orderId,
        String customerName,
        List<OrderItemResponse> items,
        BigDecimal total,
        String buyOrder,
        String status,
        String tokenWs,
        String redirectUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}

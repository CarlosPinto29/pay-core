package com.paycore.ms_orders.infrastructure.adapters.in.web;

import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.infrastructure.adapters.in.web.dto.OrderItemResponse;
import com.paycore.ms_orders.infrastructure.adapters.in.web.dto.OrderResponse;

public final class OrderWebMapper {

    private OrderWebMapper() {
    }

    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerName(),
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.name(),
                                item.quantity(),
                                item.unitPrice().amount(),
                                item.subtotal().amount()))
                        .toList(),
                order.getTotal().amount(),
                order.getBuyOrder(),
                order.getStatus().name(),
                order.getTokenWs(),
                order.getRedirectUrl(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }
}

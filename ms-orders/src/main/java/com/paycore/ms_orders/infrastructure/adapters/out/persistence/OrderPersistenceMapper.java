package com.paycore.ms_orders.infrastructure.adapters.out.persistence;

import com.paycore.ms_orders.domain.model.Money;
import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public final class OrderPersistenceMapper {

    private OrderPersistenceMapper() {
    }

    public static OrderJpaEntity toEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId());
        entity.setOrderId(order.getOrderId());
        entity.setCustomerName(order.getCustomerName());
        entity.setItems(new ArrayList<>(order.getItems().stream()
                .map(item -> new OrderItemEmbeddable(item.name(), item.quantity(), item.unitPrice().amount()))
                .toList()));
        entity.setTotal(order.getTotal().amount());
        entity.setBuyOrder(order.getBuyOrder());
        entity.setStatus(order.getStatus());
        entity.setTokenWs(order.getTokenWs());
        entity.setRedirectUrl(order.getRedirectUrl());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        return entity;
    }

    public static Order toDomain(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(item -> new OrderItem(item.getName(), item.getQuantity(), Money.clp(item.getUnitPrice())))
                .toList();
        return Order.rehydrate(
                entity.getId(),
                entity.getOrderId(),
                entity.getCustomerName(),
                items,
                Money.clp(entity.getTotal()),
                entity.getBuyOrder(),
                entity.getStatus(),
                entity.getTokenWs(),
                entity.getRedirectUrl(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}

package com.paycore.ms_orders.infrastructure.adapters.out.persistence;

import com.paycore.ms_orders.domain.model.Money;
import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.model.OrderItem;
import com.paycore.ms_orders.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderPersistenceMapperTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Test
    void toEntityAndBackPreservesData() {
        Order order = Order.create("order-1", "Cliente",
                List.of(new OrderItem("Cafe", 2, Money.clp(1500))), "ORD1", NOW);
        order.markPaymentPending("tok-1", "https://webpay/redirect", NOW);
        order.assignId(7L);

        OrderJpaEntity entity = OrderPersistenceMapper.toEntity(order);
        assertEquals(7L, entity.getId());
        assertEquals("order-1", entity.getOrderId());
        assertEquals(1, entity.getItems().size());
        assertEquals(3000L, entity.getTotal().longValue());
        assertEquals(OrderStatus.PAYMENT_PENDING, entity.getStatus());

        Order restored = OrderPersistenceMapper.toDomain(entity);
        assertEquals(7L, restored.getId());
        assertEquals("order-1", restored.getOrderId());
        assertEquals(3000L, restored.getTotal().asLong());
        assertEquals(1, restored.getItems().size());
        assertEquals("Cafe", restored.getItems().get(0).name());
        assertEquals(OrderStatus.PAYMENT_PENDING, restored.getStatus());
    }
}

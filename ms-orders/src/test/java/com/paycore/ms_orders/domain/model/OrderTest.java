package com.paycore.ms_orders.domain.model;

import com.paycore.ms_orders.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0);

    private List<OrderItem> items() {
        return List.of(
                new OrderItem("Cafe", 2, Money.clp(1500)),
                new OrderItem("Te", 1, Money.clp(1000)));
    }

    @Test
    void createComputesTotalAndStartsCreated() {
        Order order = Order.create("o1", "Cliente", items(), "ORD1", NOW);
        assertEquals(4000L, order.getTotal().asLong());
        assertEquals(OrderStatus.CREATED, order.getStatus());
    }

    @Test
    void markPaymentPendingSetsTokenAndStatus() {
        Order order = Order.create("o1", "Cliente", items(), "ORD1", NOW);
        order.markPaymentPending("tok-1", "https://webpay/redirect", NOW.plusMinutes(1));
        assertEquals(OrderStatus.PAYMENT_PENDING, order.getStatus());
        assertEquals("tok-1", order.getTokenWs());
        assertEquals("https://webpay/redirect", order.getRedirectUrl());
    }

    @Test
    void markPaidAndFailedTransition() {
        Order paid = Order.create("o1", "Cliente", items(), "ORD1", NOW);
        paid.markPaymentPending("tok", "http://x", NOW);
        paid.markPaid(NOW);
        assertEquals(OrderStatus.PAID, paid.getStatus());

        Order failed = Order.create("o2", "Cliente", items(), "ORD2", NOW);
        failed.markFailed(NOW);
        assertEquals(OrderStatus.FAILED, failed.getStatus());
    }

    @Test
    void createWithEmptyItemsFails() {
        assertThrows(InvalidOrderException.class,
                () -> Order.create("o1", "Cliente", List.of(), "ORD1", NOW));
    }

    @Test
    void itemSubtotalMultipliesUnitPrice() {
        assertEquals(3000L, new OrderItem("Cafe", 2, Money.clp(1500)).subtotal().asLong());
    }

    @Test
    void orderItemRejectsInvalidQuantity() {
        assertThrows(InvalidOrderException.class, () -> new OrderItem("Cafe", 0, Money.clp(1500)));
    }
}

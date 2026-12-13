package com.paycore.ms_orders.domain.ports.in;

import java.math.BigDecimal;

public record OrderItemCommand(String name, int quantity, BigDecimal unitPrice) {
}

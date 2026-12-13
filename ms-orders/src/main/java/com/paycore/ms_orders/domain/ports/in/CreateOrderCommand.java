package com.paycore.ms_orders.domain.ports.in;

import java.util.List;

public record CreateOrderCommand(String customerName, List<OrderItemCommand> items) {
}

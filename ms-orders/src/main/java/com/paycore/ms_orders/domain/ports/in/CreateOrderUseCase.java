package com.paycore.ms_orders.domain.ports.in;

import com.paycore.ms_orders.domain.model.Order;

public interface CreateOrderUseCase {

    Order createOrder(CreateOrderCommand command);
}

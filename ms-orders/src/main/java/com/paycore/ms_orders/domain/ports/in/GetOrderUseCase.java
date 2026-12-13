package com.paycore.ms_orders.domain.ports.in;

import com.paycore.ms_orders.domain.model.Order;

public interface GetOrderUseCase {

    Order getOrder(String orderId);
}

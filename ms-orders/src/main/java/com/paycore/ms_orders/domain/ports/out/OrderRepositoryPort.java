package com.paycore.ms_orders.domain.ports.out;

import com.paycore.ms_orders.domain.model.Order;

import java.util.Optional;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findByOrderId(String orderId);

    Optional<Order> findByTokenWs(String tokenWs);
}

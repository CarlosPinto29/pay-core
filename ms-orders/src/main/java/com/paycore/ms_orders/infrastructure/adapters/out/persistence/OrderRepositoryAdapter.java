package com.paycore.ms_orders.infrastructure.adapters.out.persistence;

import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.ports.out.OrderRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryAdapter(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity saved = orderJpaRepository.save(OrderPersistenceMapper.toEntity(order));
        order.assignId(saved.getId());
        return OrderPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findByOrderId(String orderId) {
        return orderJpaRepository.findByOrderId(orderId).map(OrderPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Order> findByTokenWs(String tokenWs) {
        return orderJpaRepository.findByTokenWs(tokenWs).map(OrderPersistenceMapper::toDomain);
    }
}

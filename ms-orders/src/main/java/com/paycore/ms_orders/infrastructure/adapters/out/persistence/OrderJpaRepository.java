package com.paycore.ms_orders.infrastructure.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, Long> {

    Optional<OrderJpaEntity> findByOrderId(String orderId);

    Optional<OrderJpaEntity> findByTokenWs(String tokenWs);
}

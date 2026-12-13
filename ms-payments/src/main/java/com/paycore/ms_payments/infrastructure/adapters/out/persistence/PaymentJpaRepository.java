package com.paycore.ms_payments.infrastructure.adapters.out.persistence;

import com.paycore.ms_payments.domain.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, Long> {

    Optional<PaymentJpaEntity> findByBuyOrder(String buyOrder);

    Optional<PaymentJpaEntity> findByTokenWs(String tokenWs);

    List<PaymentJpaEntity> findByStatusAndCreatedAtLessThanEqual(PaymentStatus status, LocalDateTime threshold);
}

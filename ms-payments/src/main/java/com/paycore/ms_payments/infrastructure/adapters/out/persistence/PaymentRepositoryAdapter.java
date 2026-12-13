package com.paycore.ms_payments.infrastructure.adapters.out.persistence;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.PaymentStatus;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.TokenWs;
import com.paycore.ms_payments.domain.ports.out.PaymentRepositoryPort;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository paymentJpaRepository;

    public PaymentRepositoryAdapter(PaymentJpaRepository paymentJpaRepository) {
        this.paymentJpaRepository = paymentJpaRepository;
    }

    @Override
    public PaymentTransaction save(PaymentTransaction transaction) {
        PaymentJpaEntity saved = paymentJpaRepository.save(PaymentPersistenceMapper.toEntity(transaction));
        transaction.assignId(saved.getId());
        return PaymentPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<PaymentTransaction> findByBuyOrder(BuyOrder buyOrder) {
        return paymentJpaRepository.findByBuyOrder(buyOrder.value())
                .map(PaymentPersistenceMapper::toDomain);
    }

    @Override
    public Optional<PaymentTransaction> findByToken(TokenWs tokenWs) {
        return paymentJpaRepository.findByTokenWs(tokenWs.value())
                .map(PaymentPersistenceMapper::toDomain);
    }

    @Override
    public List<PaymentTransaction> findExpiredPending(LocalDateTime now, Duration pendingTtl) {
        LocalDateTime threshold = now.minus(pendingTtl);
        return paymentJpaRepository.findByStatusAndCreatedAtLessThanEqual(PaymentStatus.PENDING, threshold)
                .stream()
                .map(PaymentPersistenceMapper::toDomain)
                .toList();
    }
}

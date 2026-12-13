package com.paycore.ms_payments.domain.ports.out;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.TokenWs;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepositoryPort {

    PaymentTransaction save(PaymentTransaction transaction);

    Optional<PaymentTransaction> findByBuyOrder(BuyOrder buyOrder);

    Optional<PaymentTransaction> findByToken(TokenWs tokenWs);

    List<PaymentTransaction> findExpiredPending(LocalDateTime now, Duration pendingTtl);
}

package com.paycore.ms_payments.infrastructure.adapters.in.scheduler;

import com.paycore.ms_payments.domain.ports.in.ReconcilePendingPaymentsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentReconciliationScheduler {

    private static final Logger log = LoggerFactory.getLogger(PaymentReconciliationScheduler.class);

    private final ReconcilePendingPaymentsUseCase reconcilePendingPaymentsUseCase;

    public PaymentReconciliationScheduler(ReconcilePendingPaymentsUseCase reconcilePendingPaymentsUseCase) {
        this.reconcilePendingPaymentsUseCase = reconcilePendingPaymentsUseCase;
    }

    @Scheduled(fixedDelayString = "${payment.reconciliation.interval-ms:60000}")
    public void reconcilePendingPayments() {
        int reconciled = reconcilePendingPaymentsUseCase.reconcilePendingPayments();
        if (reconciled > 0) {
            log.info("Se reconciliaron {} transacciones pendientes", reconciled);
        }
    }
}

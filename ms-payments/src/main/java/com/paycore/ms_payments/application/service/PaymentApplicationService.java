package com.paycore.ms_payments.application.service;

import com.paycore.ms_payments.domain.exception.PaymentAlreadyProcessedException;
import com.paycore.ms_payments.domain.exception.PaymentNotFoundException;
import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.CardNumber;
import com.paycore.ms_payments.domain.model.PaymentAuthorization;
import com.paycore.ms_payments.domain.model.PaymentStatus;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.PaymentType;
import com.paycore.ms_payments.domain.model.TokenWs;
import com.paycore.ms_payments.domain.ports.in.CommitPaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.CreatePaymentCommand;
import com.paycore.ms_payments.domain.ports.in.CreatePaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.GetPaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.PaymentInitResult;
import com.paycore.ms_payments.domain.ports.in.ReconcilePendingPaymentsUseCase;
import com.paycore.ms_payments.domain.ports.out.PaymentRepositoryPort;
import com.paycore.ms_payments.domain.ports.out.WebpayCreateRequest;
import com.paycore.ms_payments.domain.ports.out.WebpayCreatedTransaction;
import com.paycore.ms_payments.domain.ports.out.WebpayGatewayPort;
import com.paycore.ms_payments.domain.ports.out.WebpayTransactionResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class PaymentApplicationService implements
        CreatePaymentUseCase,
        CommitPaymentUseCase,
        GetPaymentUseCase,
        ReconcilePendingPaymentsUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final WebpayGatewayPort webpayGateway;
    private final Clock clock;
    private final Duration pendingTtl;

    public PaymentApplicationService(                                     PaymentRepositoryPort paymentRepository,
                                     WebpayGatewayPort webpayGateway,
                                     Clock clock,
                                     @Value("${payment.pending-ttl:PT15M}") Duration pendingTtl) {
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "paymentRepository es obligatorio");
        this.webpayGateway = Objects.requireNonNull(webpayGateway, "webpayGateway es obligatorio");
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
        this.pendingTtl = Objects.requireNonNull(pendingTtl, "pendingTtl es obligatorio");
    }

    @Override
    public PaymentInitResult createPayment(CreatePaymentCommand command) {
        Objects.requireNonNull(command, "El comando de creacion es obligatorio");
        LocalDateTime now = LocalDateTime.now(clock);

        Optional<PaymentTransaction> existing = paymentRepository.findByBuyOrder(command.buyOrder());
        if (existing.isPresent()) {
            return reuseOrRefresh(existing.get(), now);
        }

        PaymentTransaction transaction = PaymentTransaction.create(
                command.buyOrder(), command.sessionId(), command.amount(), command.returnUrl(), now);
        PaymentTransaction pending = paymentRepository.save(transaction);
        return openWebpaySession(pending, now);
    }

    @Override
    public PaymentTransaction commitPayment(TokenWs tokenWs) {
        Objects.requireNonNull(tokenWs, "El token_ws es obligatorio");
        LocalDateTime now = LocalDateTime.now(clock);

        PaymentTransaction transaction = paymentRepository.findByToken(tokenWs)
                .orElseThrow(() -> new PaymentNotFoundException("No existe transaccion para el token_ws indicado"));

        if (transaction.getStatus() != PaymentStatus.PENDING) {
            return transaction;
        }

        WebpayTransactionResult result = webpayGateway.commit(tokenWs);
        if (result.approved()) {
            transaction.authorize(toAuthorization(result), now);
        } else {
            transaction.reject(result.responseCode(), now);
        }
        return paymentRepository.save(transaction);
    }

    @Override
    public PaymentTransaction getByBuyOrder(BuyOrder buyOrder) {
        Objects.requireNonNull(buyOrder, "El buy_order es obligatorio");
        return paymentRepository.findByBuyOrder(buyOrder)
                .orElseThrow(() -> new PaymentNotFoundException("No existe la orden solicitada"));
    }

    @Override
    public PaymentTransaction getByToken(TokenWs tokenWs) {
        Objects.requireNonNull(tokenWs, "El token_ws es obligatorio");
        return paymentRepository.findByToken(tokenWs)
                .orElseThrow(() -> new PaymentNotFoundException("No existe transaccion para el token_ws indicado"));
    }

    @Override
    public int reconcilePendingPayments() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<PaymentTransaction> expired = paymentRepository.findExpiredPending(now, pendingTtl);

        int reconciled = 0;
        for (PaymentTransaction transaction : expired) {
            if (transaction.getTokenWs() == null) {
                transaction.markTimeout(now);
                paymentRepository.save(transaction);
                reconciled++;
                continue;
            }
            WebpayTransactionResult result = webpayGateway.status(transaction.getTokenWs());
            if (result.approved()) {
                transaction.authorize(toAuthorization(result), now);
            } else {
                transaction.markTimeout(now);
            }
            paymentRepository.save(transaction);
            reconciled++;
        }
        return reconciled;
    }

    private PaymentInitResult reuseOrRefresh(PaymentTransaction transaction, LocalDateTime now) {
        if (transaction.isReusableSession(now, pendingTtl)) {
            return toInitResult(transaction);
        }
        if (transaction.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentAlreadyProcessedException(
                    "La orden ya fue procesada con estado " + transaction.getStatus());
        }
        return openWebpaySession(transaction, now);
    }

    private PaymentInitResult openWebpaySession(PaymentTransaction transaction, LocalDateTime now) {
        WebpayCreateRequest request = new WebpayCreateRequest(
                transaction.getBuyOrder(), transaction.getSessionId(), transaction.getAmount(), transaction.getReturnUrl());
        WebpayCreatedTransaction created = webpayGateway.create(request);
        transaction.attachRedirectSession(created.tokenWs(), created.redirectUrl(), now);
        PaymentTransaction saved = paymentRepository.save(transaction);
        return toInitResult(saved);
    }

    private PaymentAuthorization toAuthorization(WebpayTransactionResult result) {
        CardNumber cardNumber = result.cardNumber() == null ? null : CardNumber.fromFullNumber(result.cardNumber());
        return new PaymentAuthorization(
                result.authorizationCode(),
                PaymentType.fromCode(result.paymentTypeCode()),
                result.installmentsNumber(),
                result.installmentsAmount(),
                cardNumber,
                result.responseCode(),
                result.transactionDate());
    }

    private PaymentInitResult toInitResult(PaymentTransaction transaction) {
        return new PaymentInitResult(
                transaction.getTokenWs(), transaction.getRedirectUrl(), transaction.getBuyOrder());
    }
}

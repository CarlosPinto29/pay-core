package com.paycore.ms_payments.domain.model;

import com.paycore.ms_payments.domain.exception.InvalidPaymentException;
import com.paycore.ms_payments.domain.exception.PaymentAlreadyProcessedException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class PaymentTransaction {

    private Long id;
    private final BuyOrder buyOrder;
    private final SessionId sessionId;
    private final Money amount;
    private final String returnUrl;
    private final LocalDateTime createdAt;

    private TokenWs tokenWs;
    private String redirectUrl;
    private PaymentStatus status;
    private PaymentType paymentType;
    private String authorizationCode;
    private Integer installmentsNumber;
    private Money installmentsAmount;
    private CardNumber cardNumber;
    private Integer responseCode;
    private LocalDateTime transactionDate;
    private LocalDateTime updatedAt;

    private PaymentTransaction(Long id,
                               BuyOrder buyOrder,
                               SessionId sessionId,
                               Money amount,
                               String returnUrl,
                               TokenWs tokenWs,
                               String redirectUrl,
                               PaymentStatus status,
                               PaymentType paymentType,
                               String authorizationCode,
                               Integer installmentsNumber,
                               Money installmentsAmount,
                               CardNumber cardNumber,
                               Integer responseCode,
                               LocalDateTime transactionDate,
                               LocalDateTime createdAt,
                               LocalDateTime updatedAt) {
        this.id = id;
        this.buyOrder = Objects.requireNonNull(buyOrder, "buyOrder es obligatorio");
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId es obligatorio");
        this.amount = Objects.requireNonNull(amount, "amount es obligatorio");
        if (returnUrl == null || returnUrl.isBlank()) {
            throw new InvalidPaymentException("La URL de retorno es obligatoria");
        }
        this.returnUrl = returnUrl;
        this.tokenWs = tokenWs;
        this.redirectUrl = redirectUrl;
        this.status = Objects.requireNonNull(status, "status es obligatorio");
        this.paymentType = paymentType;
        this.authorizationCode = authorizationCode;
        this.installmentsNumber = installmentsNumber;
        this.installmentsAmount = installmentsAmount;
        this.cardNumber = cardNumber;
        this.responseCode = responseCode;
        this.transactionDate = transactionDate;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt es obligatorio");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt es obligatorio");
    }

    public static PaymentTransaction create(BuyOrder buyOrder,
                                            SessionId sessionId,
                                            Money amount,
                                            String returnUrl,
                                            LocalDateTime now) {
        return new PaymentTransaction(null, buyOrder, sessionId, amount, returnUrl, null, null,
                PaymentStatus.PENDING, null, null, null, null, null, null, null, now, now);
    }

    public static PaymentTransaction rehydrate(Long id,
                                               BuyOrder buyOrder,
                                               SessionId sessionId,
                                               Money amount,
                                               String returnUrl,
                                               TokenWs tokenWs,
                                               String redirectUrl,
                                               PaymentStatus status,
                                               PaymentType paymentType,
                                               String authorizationCode,
                                               Integer installmentsNumber,
                                               Money installmentsAmount,
                                               CardNumber cardNumber,
                                               Integer responseCode,
                                               LocalDateTime transactionDate,
                                               LocalDateTime createdAt,
                                               LocalDateTime updatedAt) {
        return new PaymentTransaction(id, buyOrder, sessionId, amount, returnUrl, tokenWs, redirectUrl, status,
                paymentType, authorizationCode, installmentsNumber, installmentsAmount, cardNumber, responseCode,
                transactionDate, createdAt, updatedAt);
    }

    public void attachRedirectSession(TokenWs token, String redirectUrl, LocalDateTime now) {
        Objects.requireNonNull(token, "token_ws es obligatorio");
        if (redirectUrl == null || redirectUrl.isBlank()) {
            throw new InvalidPaymentException("La URL de redireccion de Webpay es obligatoria");
        }
        if (status != PaymentStatus.PENDING) {
            throw new PaymentAlreadyProcessedException(
                    "No se puede asociar una sesion a una transaccion en estado " + status);
        }
        this.tokenWs = token;
        this.redirectUrl = redirectUrl;
        touch(now);
    }

    public void authorize(PaymentAuthorization authorization, LocalDateTime now) {
        Objects.requireNonNull(authorization, "La autorizacion es obligatoria");
        if (status != PaymentStatus.PENDING) {
            throw new PaymentAlreadyProcessedException(
                    "Solo se puede autorizar una transaccion PENDING, estado actual: " + status);
        }
        this.status = PaymentStatus.AUTHORIZED;
        this.authorizationCode = authorization.authorizationCode();
        this.paymentType = authorization.paymentType();
        this.installmentsNumber = authorization.installmentsNumber();
        this.installmentsAmount = authorization.installmentsAmount();
        this.cardNumber = authorization.cardNumber();
        this.responseCode = authorization.responseCode();
        this.transactionDate = authorization.transactionDate() != null ? authorization.transactionDate() : now;
        touch(now);
    }

    public void reject(Integer responseCode, LocalDateTime now) {
        if (status != PaymentStatus.PENDING) {
            throw new PaymentAlreadyProcessedException(
                    "Solo se puede rechazar una transaccion PENDING, estado actual: " + status);
        }
        this.status = PaymentStatus.FAILED;
        this.responseCode = responseCode;
        touch(now);
    }

    public void markTimeout(LocalDateTime now) {
        if (status != PaymentStatus.PENDING) {
            throw new PaymentAlreadyProcessedException(
                    "Solo se puede marcar TIMEOUT sobre una transaccion PENDING, estado actual: " + status);
        }
        this.status = PaymentStatus.TIMEOUT;
        touch(now);
    }

    public void reverse(LocalDateTime now) {
        if (status != PaymentStatus.AUTHORIZED) {
            throw new PaymentAlreadyProcessedException(
                    "Solo se puede revertir una transaccion AUTHORIZED, estado actual: " + status);
        }
        this.status = PaymentStatus.REVERSED;
        touch(now);
    }

    public boolean isReusableSession(LocalDateTime now, Duration pendingTtl) {
        Objects.requireNonNull(now, "now es obligatorio");
        Objects.requireNonNull(pendingTtl, "pendingTtl es obligatorio");
        return status == PaymentStatus.PENDING
                && tokenWs != null
                && createdAt.plus(pendingTtl).isAfter(now);
    }

    public boolean isExpiredPending(LocalDateTime now, Duration pendingTtl) {
        Objects.requireNonNull(now, "now es obligatorio");
        Objects.requireNonNull(pendingTtl, "pendingTtl es obligatorio");
        return status == PaymentStatus.PENDING && !createdAt.plus(pendingTtl).isAfter(now);
    }

    private void touch(LocalDateTime now) {
        this.updatedAt = Objects.requireNonNull(now, "now es obligatorio");
    }

    public Long getId() {
        return id;
    }

    public void assignId(Long id) {
        this.id = id;
    }

    public BuyOrder getBuyOrder() {
        return buyOrder;
    }

    public SessionId getSessionId() {
        return sessionId;
    }

    public Money getAmount() {
        return amount;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public TokenWs getTokenWs() {
        return tokenWs;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public String getAuthorizationCode() {
        return authorizationCode;
    }

    public Integer getInstallmentsNumber() {
        return installmentsNumber;
    }

    public Money getInstallmentsAmount() {
        return installmentsAmount;
    }

    public CardNumber getCardNumber() {
        return cardNumber;
    }

    public Integer getResponseCode() {
        return responseCode;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

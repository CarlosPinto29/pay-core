package com.paycore.ms_payments.infrastructure.adapters.out.persistence;

import com.paycore.ms_payments.domain.model.PaymentStatus;
import com.paycore.ms_payments.domain.model.PaymentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "payment_transactions",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_buy_order", columnNames = "buy_order"))
public class PaymentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "buy_order", nullable = false, length = 26)
    private String buyOrder;

    @Column(name = "session_id", nullable = false, length = 61)
    private String sessionId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 0)
    private BigDecimal amount;

    @Column(name = "return_url", nullable = false, length = 255)
    private String returnUrl;

    @Column(name = "token_ws", length = 255)
    private String tokenWs;

    @Column(name = "redirect_url", length = 512)
    private String redirectUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", length = 20)
    private PaymentType paymentType;

    @Column(name = "authorization_code", length = 10)
    private String authorizationCode;

    @Column(name = "installments_number")
    private Integer installmentsNumber;

    @Column(name = "installments_amount", precision = 19, scale = 0)
    private BigDecimal installmentsAmount;

    @Column(name = "card_number", length = 4)
    private String cardNumber;

    @Column(name = "response_code")
    private Integer responseCode;

    @Column(name = "transaction_date")
    private LocalDateTime transactionDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected PaymentJpaEntity() {
    }
}

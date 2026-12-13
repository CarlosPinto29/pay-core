package com.paycore.ms_payments.infrastructure.adapters.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        @JsonProperty("token_ws") String tokenWs,
        @JsonProperty("redirect_url") String redirectUrl,
        @JsonProperty("amount") BigDecimal amount,
        @JsonProperty("status") String status,
        @JsonProperty("payment_type") String paymentType,
        @JsonProperty("authorization_code") String authorizationCode,
        @JsonProperty("installments_number") Integer installmentsNumber,
        @JsonProperty("installments_amount") BigDecimal installmentsAmount,
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("response_code") Integer responseCode,
        @JsonProperty("transaction_date") LocalDateTime transactionDate,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("updated_at") LocalDateTime updatedAt) {
}

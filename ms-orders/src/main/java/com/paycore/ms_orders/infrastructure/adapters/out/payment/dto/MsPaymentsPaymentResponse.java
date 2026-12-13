package com.paycore.ms_orders.infrastructure.adapters.out.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record MsPaymentsPaymentResponse(
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("status") String status,
        @JsonProperty("payment_type") String paymentType,
        @JsonProperty("authorization_code") String authorizationCode,
        @JsonProperty("response_code") Integer responseCode,
        @JsonProperty("amount") BigDecimal amount,
        @JsonProperty("card_number") String cardNumber) {
}

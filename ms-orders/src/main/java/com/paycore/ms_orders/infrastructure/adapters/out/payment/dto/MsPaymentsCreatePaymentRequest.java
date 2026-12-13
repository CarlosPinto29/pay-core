package com.paycore.ms_orders.infrastructure.adapters.out.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MsPaymentsCreatePaymentRequest(
        @JsonProperty("amount") long amount,
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        @JsonProperty("return_url") String returnUrl) {
}

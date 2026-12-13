package com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayCreateTransactionRequest(
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        @JsonProperty("amount") long amount,
        @JsonProperty("return_url") String returnUrl) {
}

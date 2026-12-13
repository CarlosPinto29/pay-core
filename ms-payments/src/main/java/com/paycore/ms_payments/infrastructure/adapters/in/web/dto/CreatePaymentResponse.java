package com.paycore.ms_payments.infrastructure.adapters.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreatePaymentResponse(
        @JsonProperty("token_ws") String tokenWs,
        @JsonProperty("redirect_url") String redirectUrl,
        @JsonProperty("buy_order") String buyOrder) {
}

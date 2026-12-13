package com.paycore.ms_orders.infrastructure.adapters.out.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MsPaymentsCreatePaymentResponse(
        @JsonProperty("token_ws") String tokenWs,
        @JsonProperty("redirect_url") String redirectUrl,
        @JsonProperty("buy_order") String buyOrder) {
}

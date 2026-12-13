package com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayCreateTransactionResponse(
        @JsonProperty("token") String token,
        @JsonProperty("url") String url) {
}

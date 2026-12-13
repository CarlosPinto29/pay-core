package com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayCardDetail(
        @JsonProperty("card_number") String cardNumber) {
}

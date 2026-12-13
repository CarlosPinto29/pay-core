package com.paycore.ms_payments.infrastructure.adapters.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que cero")
        @JsonProperty("amount") BigDecimal amount,

        @NotBlank(message = "El buy_order es obligatorio")
        @Size(max = 26, message = "El buy_order no puede superar 26 caracteres")
        @JsonProperty("buy_order") String buyOrder,

        @Size(max = 61, message = "El session_id no puede superar 61 caracteres")
        @JsonProperty("session_id") String sessionId,

        @NotBlank(message = "La return_url es obligatoria")
        @JsonProperty("return_url") String returnUrl) {
}

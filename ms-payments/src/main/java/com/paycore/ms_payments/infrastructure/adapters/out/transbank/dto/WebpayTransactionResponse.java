package com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WebpayTransactionResponse(
        @JsonProperty("vci") String vci,
        @JsonProperty("amount") Long amount,
        @JsonProperty("status") String status,
        @JsonProperty("buy_order") String buyOrder,
        @JsonProperty("session_id") String sessionId,
        @JsonProperty("card_detail") WebpayCardDetail cardDetail,
        @JsonProperty("accounting_date") String accountingDate,
        @JsonProperty("transaction_date") String transactionDate,
        @JsonProperty("authorization_code") String authorizationCode,
        @JsonProperty("payment_type_code") String paymentTypeCode,
        @JsonProperty("response_code") Integer responseCode,
        @JsonProperty("installments_number") Integer installmentsNumber,
        @JsonProperty("installments_amount") Long installmentsAmount,
        @JsonProperty("balance") Long balance) {
}

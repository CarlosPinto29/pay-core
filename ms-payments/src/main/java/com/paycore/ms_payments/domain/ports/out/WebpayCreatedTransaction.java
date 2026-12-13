package com.paycore.ms_payments.domain.ports.out;

import com.paycore.ms_payments.domain.model.TokenWs;

public record WebpayCreatedTransaction(
        TokenWs tokenWs,
        String redirectUrl) {
}

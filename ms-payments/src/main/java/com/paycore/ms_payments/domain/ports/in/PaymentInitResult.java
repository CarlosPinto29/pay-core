package com.paycore.ms_payments.domain.ports.in;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.TokenWs;

public record PaymentInitResult(
        TokenWs tokenWs,
        String redirectUrl,
        BuyOrder buyOrder) {
}

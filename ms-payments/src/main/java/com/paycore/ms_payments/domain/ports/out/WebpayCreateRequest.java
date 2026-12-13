package com.paycore.ms_payments.domain.ports.out;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.Money;
import com.paycore.ms_payments.domain.model.SessionId;

public record WebpayCreateRequest(
        BuyOrder buyOrder,
        SessionId sessionId,
        Money amount,
        String returnUrl) {
}

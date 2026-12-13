package com.paycore.ms_payments.domain.ports.in;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.TokenWs;

public interface GetPaymentUseCase {

    PaymentTransaction getByBuyOrder(BuyOrder buyOrder);

    PaymentTransaction getByToken(TokenWs tokenWs);
}

package com.paycore.ms_payments.domain.ports.in;

import com.paycore.ms_payments.domain.model.PaymentTransaction;
import com.paycore.ms_payments.domain.model.TokenWs;

public interface CommitPaymentUseCase {

    PaymentTransaction commitPayment(TokenWs tokenWs);
}

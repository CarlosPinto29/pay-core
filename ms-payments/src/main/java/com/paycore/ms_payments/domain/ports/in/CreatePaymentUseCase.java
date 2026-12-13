package com.paycore.ms_payments.domain.ports.in;

public interface CreatePaymentUseCase {

    PaymentInitResult createPayment(CreatePaymentCommand command);
}

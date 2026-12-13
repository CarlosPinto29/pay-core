package com.paycore.ms_orders.domain.ports.out;

public interface PaymentServicePort {

    PaymentSession createPayment(PaymentOrderRequest request);

    PaymentStatusResult commitPayment(String tokenWs);

    PaymentStatusResult getPaymentStatus(String buyOrder);
}

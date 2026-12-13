package com.paycore.ms_orders.infrastructure.adapters.out.payment;

import com.paycore.ms_orders.domain.exception.PaymentServiceException;
import com.paycore.ms_orders.domain.ports.out.PaymentOrderRequest;
import com.paycore.ms_orders.domain.ports.out.PaymentServicePort;
import com.paycore.ms_orders.domain.ports.out.PaymentSession;
import com.paycore.ms_orders.domain.ports.out.PaymentStatusResult;
import com.paycore.ms_orders.infrastructure.adapters.out.payment.dto.MsPaymentsCreatePaymentRequest;
import com.paycore.ms_orders.infrastructure.adapters.out.payment.dto.MsPaymentsCreatePaymentResponse;
import com.paycore.ms_orders.infrastructure.adapters.out.payment.dto.MsPaymentsPaymentResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MsPaymentsClientAdapter implements PaymentServicePort {

    private static final String PAYMENTS_PATH = "/api/v1/payments";

    private final RestClient msPaymentsRestClient;

    public MsPaymentsClientAdapter(RestClient msPaymentsRestClient) {
        this.msPaymentsRestClient = msPaymentsRestClient;
    }

    @Override
    public PaymentSession createPayment(PaymentOrderRequest request) {
        MsPaymentsCreatePaymentRequest body = new MsPaymentsCreatePaymentRequest(
                request.amount(), request.buyOrder(), request.sessionId(), request.returnUrl());
        try {
            MsPaymentsCreatePaymentResponse response = msPaymentsRestClient.post()
                    .uri(PAYMENTS_PATH)
                    .body(body)
                    .retrieve()
                    .body(MsPaymentsCreatePaymentResponse.class);

            if (response == null || response.tokenWs() == null || response.redirectUrl() == null) {
                throw new PaymentServiceException("Respuesta invalida de ms-payments al iniciar el pago");
            }
            return new PaymentSession(response.tokenWs(), response.redirectUrl());
        } catch (RestClientException ex) {
            throw new PaymentServiceException("No fue posible iniciar el pago en ms-payments", ex);
        }
    }

    @Override
    public PaymentStatusResult commitPayment(String tokenWs) {
        try {
            MsPaymentsPaymentResponse response = msPaymentsRestClient.post()
                    .uri(uriBuilder -> uriBuilder.path(PAYMENTS_PATH + "/commit")
                            .queryParam("token_ws", tokenWs)
                            .build())
                    .retrieve()
                    .body(MsPaymentsPaymentResponse.class);
            return toResult(response);
        } catch (RestClientException ex) {
            throw new PaymentServiceException("No fue posible confirmar el pago en ms-payments", ex);
        }
    }

    @Override
    public PaymentStatusResult getPaymentStatus(String buyOrder) {
        try {
            MsPaymentsPaymentResponse response = msPaymentsRestClient.get()
                    .uri(PAYMENTS_PATH + "/" + buyOrder)
                    .retrieve()
                    .body(MsPaymentsPaymentResponse.class);
            return toResult(response);
        } catch (RestClientException ex) {
            throw new PaymentServiceException("No fue posible consultar el pago en ms-payments", ex);
        }
    }

    private PaymentStatusResult toResult(MsPaymentsPaymentResponse response) {
        if (response == null) {
            throw new PaymentServiceException("Respuesta vacia de ms-payments");
        }
        return new PaymentStatusResult(
                response.buyOrder(),
                response.status(),
                response.paymentType(),
                response.authorizationCode(),
                response.responseCode(),
                response.amount(),
                response.cardNumber());
    }
}

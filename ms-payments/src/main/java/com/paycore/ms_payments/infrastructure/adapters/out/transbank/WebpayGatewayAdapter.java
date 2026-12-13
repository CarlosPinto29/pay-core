package com.paycore.ms_payments.infrastructure.adapters.out.transbank;

import com.paycore.ms_payments.domain.exception.PaymentGatewayException;
import com.paycore.ms_payments.domain.model.Money;
import com.paycore.ms_payments.domain.model.TokenWs;
import com.paycore.ms_payments.domain.ports.out.WebpayCreateRequest;
import com.paycore.ms_payments.domain.ports.out.WebpayCreatedTransaction;
import com.paycore.ms_payments.domain.ports.out.WebpayGatewayPort;
import com.paycore.ms_payments.domain.ports.out.WebpayTransactionResult;
import com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto.WebpayCreateTransactionRequest;
import com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto.WebpayCreateTransactionResponse;
import com.paycore.ms_payments.infrastructure.adapters.out.transbank.dto.WebpayTransactionResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

@Component
public class WebpayGatewayAdapter implements WebpayGatewayPort {

    private static final String TRANSACTIONS_PATH = "/rswebpaytransaction/api/webpay/v1.2/transactions";
    private static final String AUTHORIZED_STATUS = "AUTHORIZED";

    private final RestClient transbankRestClient;

    public WebpayGatewayAdapter(RestClient transbankRestClient) {
        this.transbankRestClient = transbankRestClient;
    }

    @Override
    public WebpayCreatedTransaction create(WebpayCreateRequest request) {
        WebpayCreateTransactionRequest body = new WebpayCreateTransactionRequest(
                request.buyOrder().value(),
                request.sessionId().value(),
                request.amount().amount().longValue(),
                request.returnUrl());
        try {
            WebpayCreateTransactionResponse response = transbankRestClient.post()
                    .uri(TRANSACTIONS_PATH)
                    .body(body)
                    .retrieve()
                    .body(WebpayCreateTransactionResponse.class);

            if (response == null || response.token() == null || response.url() == null) {
                throw new PaymentGatewayException("Respuesta invalida de Webpay al iniciar la transaccion");
            }
            return new WebpayCreatedTransaction(TokenWs.of(response.token()), response.url());
        } catch (RestClientException ex) {
            throw new PaymentGatewayException("No fue posible iniciar la transaccion en Webpay", ex);
        }
    }

    @Override
    public WebpayTransactionResult commit(TokenWs tokenWs) {
        try {
            WebpayTransactionResponse response = transbankRestClient.put()
                    .uri(TRANSACTIONS_PATH + "/" + tokenWs.value())
                    .retrieve()
                    .body(WebpayTransactionResponse.class);
            return toResult(response, tokenWs);
        } catch (RestClientException ex) {
            throw new PaymentGatewayException("No fue posible confirmar la transaccion en Webpay", ex);
        }
    }

    @Override
    public WebpayTransactionResult status(TokenWs tokenWs) {
        try {
            WebpayTransactionResponse response = transbankRestClient.get()
                    .uri(TRANSACTIONS_PATH + "/" + tokenWs.value())
                    .retrieve()
                    .body(WebpayTransactionResponse.class);
            return toResult(response, tokenWs);
        } catch (RestClientException ex) {
            throw new PaymentGatewayException("No fue posible consultar el estado de la transaccion en Webpay", ex);
        }
    }

    private WebpayTransactionResult toResult(WebpayTransactionResponse response, TokenWs tokenWs) {
        if (response == null) {
            throw new PaymentGatewayException(
                    "Respuesta vacia de Webpay para el token_ws " + tokenWs.value());
        }
        Money installmentsAmount = response.installmentsAmount() != null && response.installmentsAmount() > 0
                ? Money.clp(response.installmentsAmount())
                : null;
        String cardNumber = response.cardDetail() != null ? response.cardDetail().cardNumber() : null;
        boolean approved = AUTHORIZED_STATUS.equalsIgnoreCase(response.status());

        return new WebpayTransactionResult(
                response.authorizationCode(),
                response.paymentTypeCode(),
                response.installmentsNumber(),
                installmentsAmount,
                cardNumber,
                response.responseCode(),
                parseTransactionDate(response.transactionDate()),
                approved);
    }

    private LocalDateTime parseTransactionDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
    }
}

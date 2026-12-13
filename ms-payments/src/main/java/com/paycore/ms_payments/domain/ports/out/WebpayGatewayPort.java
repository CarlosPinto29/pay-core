package com.paycore.ms_payments.domain.ports.out;

import com.paycore.ms_payments.domain.model.TokenWs;

public interface WebpayGatewayPort {

    WebpayCreatedTransaction create(WebpayCreateRequest request);

    WebpayTransactionResult commit(TokenWs tokenWs);

    WebpayTransactionResult status(TokenWs tokenWs);
}

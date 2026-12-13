package com.paycore.ms_payments.infrastructure.adapters.in.web;

import com.paycore.ms_payments.domain.model.BuyOrder;
import com.paycore.ms_payments.domain.model.Money;
import com.paycore.ms_payments.domain.model.SessionId;
import com.paycore.ms_payments.domain.model.TokenWs;
import com.paycore.ms_payments.domain.ports.in.CommitPaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.CreatePaymentCommand;
import com.paycore.ms_payments.domain.ports.in.CreatePaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.GetPaymentUseCase;
import com.paycore.ms_payments.domain.ports.in.PaymentInitResult;
import com.paycore.ms_payments.infrastructure.adapters.in.web.dto.CreatePaymentRequest;
import com.paycore.ms_payments.infrastructure.adapters.in.web.dto.CreatePaymentResponse;
import com.paycore.ms_payments.infrastructure.adapters.in.web.dto.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final CreatePaymentUseCase createPaymentUseCase;
    private final CommitPaymentUseCase commitPaymentUseCase;
    private final GetPaymentUseCase getPaymentUseCase;

    public PaymentController(CreatePaymentUseCase createPaymentUseCase,
                             CommitPaymentUseCase commitPaymentUseCase,
                             GetPaymentUseCase getPaymentUseCase) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.commitPaymentUseCase = commitPaymentUseCase;
        this.getPaymentUseCase = getPaymentUseCase;
    }

    @PostMapping
    public ResponseEntity<CreatePaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        BuyOrder buyOrder = BuyOrder.of(request.buyOrder());
        SessionId sessionId = SessionId.of(resolveSessionId(request.sessionId(), buyOrder));
        Money amount = Money.clp(request.amount());

        CreatePaymentCommand command = new CreatePaymentCommand(buyOrder, sessionId, amount, request.returnUrl());
        PaymentInitResult result = createPaymentUseCase.createPayment(command);

        CreatePaymentResponse response = new CreatePaymentResponse(
                result.tokenWs().value(), result.redirectUrl(), result.buyOrder().value());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/commit")
    public PaymentResponse commit(@RequestParam("token_ws") String tokenWs) {
        return PaymentWebMapper.toResponse(commitPaymentUseCase.commitPayment(TokenWs.of(tokenWs)));
    }

    @GetMapping("/{buyOrder}")
    public PaymentResponse getByBuyOrder(@PathVariable String buyOrder) {
        return PaymentWebMapper.toResponse(getPaymentUseCase.getByBuyOrder(BuyOrder.of(buyOrder)));
    }

    private String resolveSessionId(String sessionId, BuyOrder buyOrder) {
        if (sessionId != null && !sessionId.isBlank()) {
            return sessionId;
        }
        return "SESSION" + buyOrder.value();
    }
}

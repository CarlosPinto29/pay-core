package com.paycore.ms_orders.infrastructure.adapters.in.web;

import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.ports.in.HandlePaymentReturnUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/orders")
public class PaymentReturnController {

    private static final Logger log = LoggerFactory.getLogger(PaymentReturnController.class);

    private final HandlePaymentReturnUseCase handlePaymentReturnUseCase;
    private final String resultUrl;

    public PaymentReturnController(HandlePaymentReturnUseCase handlePaymentReturnUseCase,
                                   @Value("${clients.checkout.result-url}") String resultUrl) {
        this.handlePaymentReturnUseCase = handlePaymentReturnUseCase;
        this.resultUrl = resultUrl;
    }

    @RequestMapping(value = "/return", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Void> handleReturn(@RequestParam MultiValueMap<String, String> params) {
        String tokenWs = params.getFirst("token_ws");
        if (tokenWs == null || tokenWs.isBlank()) {
            return redirect(resultUrl + "?status=ABORTED");
        }
        try {
            Order order = handlePaymentReturnUseCase.handleReturn(tokenWs);
            return redirect(resultUrl + "?orderId=" + order.getOrderId() + "&status=" + order.getStatus().name());
        } catch (Exception ex) {
            log.warn("No se pudo confirmar el pago al volver de Webpay: {}", ex.getMessage());
            return redirect(resultUrl + "?status=ERROR");
        }
    }

    private ResponseEntity<Void> redirect(String url) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();
    }
}

package com.paycore.ms_orders.infrastructure.adapters.in.web;

import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.ports.in.ConfirmOrderPaymentUseCase;
import com.paycore.ms_orders.domain.ports.in.CreateOrderCommand;
import com.paycore.ms_orders.domain.ports.in.CreateOrderUseCase;
import com.paycore.ms_orders.domain.ports.in.GetOrderUseCase;
import com.paycore.ms_orders.domain.ports.in.OrderItemCommand;
import com.paycore.ms_orders.infrastructure.adapters.in.web.dto.CreateOrderRequest;
import com.paycore.ms_orders.infrastructure.adapters.in.web.dto.OrderResponse;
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
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ConfirmOrderPaymentUseCase confirmOrderPaymentUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           GetOrderUseCase getOrderUseCase,
                           ConfirmOrderPaymentUseCase confirmOrderPaymentUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.confirmOrderPaymentUseCase = confirmOrderPaymentUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        CreateOrderCommand command = new CreateOrderCommand(
                request.customerName(),
                request.items().stream()
                        .map(item -> new OrderItemCommand(item.name(), item.quantity(), item.unitPrice()))
                        .toList());
        Order order = createOrderUseCase.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderWebMapper.toResponse(order));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getByOrderId(@PathVariable String orderId) {
        return OrderWebMapper.toResponse(getOrderUseCase.getOrder(orderId));
    }

    @PostMapping("/{orderId}/confirm")
    public OrderResponse confirm(@PathVariable String orderId, @RequestParam("token_ws") String tokenWs) {
        return OrderWebMapper.toResponse(confirmOrderPaymentUseCase.confirmPayment(orderId, tokenWs));
    }
}

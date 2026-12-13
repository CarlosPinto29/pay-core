package com.paycore.ms_orders.application.service;

import com.paycore.ms_orders.domain.exception.InvalidOrderException;
import com.paycore.ms_orders.domain.exception.OrderNotFoundException;
import com.paycore.ms_orders.domain.exception.PaymentServiceException;
import com.paycore.ms_orders.domain.model.Money;
import com.paycore.ms_orders.domain.model.Order;
import com.paycore.ms_orders.domain.model.OrderItem;
import com.paycore.ms_orders.domain.model.OrderStatus;
import com.paycore.ms_orders.domain.ports.in.ConfirmOrderPaymentUseCase;
import com.paycore.ms_orders.domain.ports.in.CreateOrderCommand;
import com.paycore.ms_orders.domain.ports.in.CreateOrderUseCase;
import com.paycore.ms_orders.domain.ports.in.GetOrderUseCase;
import com.paycore.ms_orders.domain.ports.in.HandlePaymentReturnUseCase;
import com.paycore.ms_orders.domain.ports.out.OrderRepositoryPort;
import com.paycore.ms_orders.domain.ports.out.PaymentOrderRequest;
import com.paycore.ms_orders.domain.ports.out.PaymentServicePort;
import com.paycore.ms_orders.domain.ports.out.PaymentSession;
import com.paycore.ms_orders.domain.ports.out.PaymentStatusResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderApplicationService implements CreateOrderUseCase, GetOrderUseCase, ConfirmOrderPaymentUseCase,
        HandlePaymentReturnUseCase {

    private static final String AUTHORIZED = "AUTHORIZED";
    private static final Set<String> FAILURE_STATUSES = Set.of("FAILED", "REVERSED", "TIMEOUT");

    private final OrderRepositoryPort orderRepository;
    private final PaymentServicePort paymentService;
    private final Clock clock;
    private final String checkoutReturnUrl;
    private final SecureRandom random = new SecureRandom();

    public OrderApplicationService(OrderRepositoryPort orderRepository,
                                   PaymentServicePort paymentService,
                                   Clock clock,
                                   @Value("${clients.checkout.return-url}") String checkoutReturnUrl) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository es obligatorio");
        this.paymentService = Objects.requireNonNull(paymentService, "paymentService es obligatorio");
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
        this.checkoutReturnUrl = Objects.requireNonNull(checkoutReturnUrl, "checkoutReturnUrl es obligatorio");
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        Objects.requireNonNull(command, "El comando de creacion es obligatorio");
        if (command.items() == null || command.items().isEmpty()) {
            throw new InvalidOrderException("La orden debe tener al menos un item");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        String orderId = UUID.randomUUID().toString();
        String buyOrder = generateBuyOrder();

        List<OrderItem> items = command.items().stream()
                .map(item -> new OrderItem(item.name(), item.quantity(), Money.clp(item.unitPrice())))
                .toList();

        Order order = Order.create(orderId, command.customerName(), items, buyOrder, now);
        Order saved = orderRepository.save(order);

        try {
            PaymentSession session = paymentService.createPayment(new PaymentOrderRequest(
                    saved.getBuyOrder(), saved.getOrderId(), saved.getTotal().asLong(), checkoutReturnUrl));
            saved.markPaymentPending(session.tokenWs(), session.redirectUrl(), now);
            return orderRepository.save(saved);
        } catch (PaymentServiceException ex) {
            saved.markFailed(now);
            orderRepository.save(saved);
            throw ex;
        }
    }

    @Override
    public Order getOrder(String orderId) {
        Order order = findByOrderId(orderId);
        if (order.getStatus() == OrderStatus.PAYMENT_PENDING && order.getTokenWs() != null) {
            order = refreshStatus(order);
        }
        return order;
    }

    @Override
    public Order confirmPayment(String orderId, String tokenWs) {
        if (tokenWs == null || tokenWs.isBlank()) {
            throw new InvalidOrderException("El token_ws es obligatorio");
        }
        Order order = findByOrderId(orderId);
        if (order.getStatus() == OrderStatus.PAID) {
            return order;
        }
        if (order.getTokenWs() != null && !order.getTokenWs().equals(tokenWs)) {
            throw new InvalidOrderException("El token_ws no corresponde a la orden indicada");
        }

        PaymentStatusResult result = paymentService.commitPayment(tokenWs);
        LocalDateTime now = LocalDateTime.now(clock);
        if (AUTHORIZED.equalsIgnoreCase(result.status())) {
            order.markPaid(now);
        } else {
            order.markFailed(now);
        }
        return orderRepository.save(order);
    }

    @Override
    public Order handleReturn(String tokenWs) {
        if (tokenWs == null || tokenWs.isBlank()) {
            throw new InvalidOrderException("El token_ws es obligatorio");
        }
        Order order = orderRepository.findByTokenWs(tokenWs)
                .orElseThrow(() -> new OrderNotFoundException("No existe una orden asociada al token recibido"));
        return confirmPayment(order.getOrderId(), tokenWs);
    }

    private Order refreshStatus(Order order) {
        try {
            PaymentStatusResult result = paymentService.getPaymentStatus(order.getBuyOrder());
            String status = result.status() == null ? "" : result.status().toUpperCase(Locale.ROOT);
            LocalDateTime now = LocalDateTime.now(clock);
            if (AUTHORIZED.equals(status)) {
                order.markPaid(now);
                return orderRepository.save(order);
            }
            if (FAILURE_STATUSES.contains(status)) {
                order.markFailed(now);
                return orderRepository.save(order);
            }
            return order;
        } catch (PaymentServiceException ex) {
            return order;
        }
    }

    private Order findByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("El orderId es obligatorio");
        }
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("No existe la orden solicitada"));
    }

    private String generateBuyOrder() {
        long millis = clock.millis();
        int suffix = random.nextInt(10_000);
        return "ORD" + millis + String.format("%04d", suffix);
    }
}

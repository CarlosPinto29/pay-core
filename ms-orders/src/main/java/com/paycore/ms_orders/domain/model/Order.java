package com.paycore.ms_orders.domain.model;

import com.paycore.ms_orders.domain.exception.InvalidOrderException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Order {

    private Long id;
    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items;
    private final Money total;
    private final String buyOrder;
    private final LocalDateTime createdAt;

    private OrderStatus status;
    private String tokenWs;
    private String redirectUrl;
    private LocalDateTime updatedAt;

    private Order(Long id,
                  String orderId,
                  String customerName,
                  List<OrderItem> items,
                  Money total,
                  String buyOrder,
                  OrderStatus status,
                  String tokenWs,
                  String redirectUrl,
                  LocalDateTime createdAt,
                  LocalDateTime updatedAt) {
        this.id = id;
        this.orderId = Objects.requireNonNull(orderId, "El orderId es obligatorio");
        this.customerName = Objects.requireNonNull(customerName, "El nombre del cliente es obligatorio");
        this.items = List.copyOf(items);
        this.total = Objects.requireNonNull(total, "El total es obligatorio");
        this.buyOrder = Objects.requireNonNull(buyOrder, "El buy_order es obligatorio");
        this.status = Objects.requireNonNull(status, "El estado es obligatorio");
        this.tokenWs = tokenWs;
        this.redirectUrl = redirectUrl;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt es obligatorio");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt es obligatorio");
    }

    public static Order create(String orderId,
                               String customerName,
                               List<OrderItem> items,
                               String buyOrder,
                               LocalDateTime now) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("El orderId es obligatorio");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new InvalidOrderException("El nombre del cliente es obligatorio");
        }
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("La orden debe tener al menos un item");
        }
        if (buyOrder == null || buyOrder.isBlank()) {
            throw new InvalidOrderException("El buy_order es obligatorio");
        }
        Money total = items.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.clp(0), Money::add);
        if (total.amount().signum() <= 0) {
            throw new InvalidOrderException("El total de la orden debe ser mayor que cero");
        }
        return new Order(null, orderId, customerName, items, total, buyOrder,
                OrderStatus.CREATED, null, null, now, now);
    }

    public static Order rehydrate(Long id,
                                  String orderId,
                                  String customerName,
                                  List<OrderItem> items,
                                  Money total,
                                  String buyOrder,
                                  OrderStatus status,
                                  String tokenWs,
                                  String redirectUrl,
                                  LocalDateTime createdAt,
                                  LocalDateTime updatedAt) {
        return new Order(id, orderId, customerName, items, total, buyOrder, status,
                tokenWs, redirectUrl, createdAt, updatedAt);
    }

    public void markPaymentPending(String tokenWs, String redirectUrl, LocalDateTime now) {
        if (tokenWs == null || tokenWs.isBlank()) {
            throw new InvalidOrderException("El token_ws es obligatorio para marcar el pago como pendiente");
        }
        if (redirectUrl == null || redirectUrl.isBlank()) {
            throw new InvalidOrderException("La URL de redireccion es obligatoria para marcar el pago como pendiente");
        }
        if (status == OrderStatus.PAID || status == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("No se puede iniciar el pago de una orden en estado " + status);
        }
        this.tokenWs = tokenWs;
        this.redirectUrl = redirectUrl;
        this.status = OrderStatus.PAYMENT_PENDING;
        touch(now);
    }

    public void markPaid(LocalDateTime now) {
        if (status == OrderStatus.PAID) {
            return;
        }
        this.status = OrderStatus.PAID;
        touch(now);
    }

    public void markFailed(LocalDateTime now) {
        this.status = OrderStatus.FAILED;
        touch(now);
    }

    public void cancel(LocalDateTime now) {
        if (status == OrderStatus.PAID) {
            throw new InvalidOrderException("No se puede cancelar una orden ya pagada");
        }
        this.status = OrderStatus.CANCELLED;
        touch(now);
    }

    private void touch(LocalDateTime now) {
        this.updatedAt = Objects.requireNonNull(now, "now es obligatorio");
    }

    public Long getId() {
        return id;
    }

    public void assignId(Long id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Money getTotal() {
        return total;
    }

    public String getBuyOrder() {
        return buyOrder;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getTokenWs() {
        return tokenWs;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

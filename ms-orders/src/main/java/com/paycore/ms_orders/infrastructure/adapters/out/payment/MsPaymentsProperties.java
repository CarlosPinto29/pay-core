package com.paycore.ms_orders.infrastructure.adapters.out.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clients.ms-payments")
public record MsPaymentsProperties(String baseUrl) {
}

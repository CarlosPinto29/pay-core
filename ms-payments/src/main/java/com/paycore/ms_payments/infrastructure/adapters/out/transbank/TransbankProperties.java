package com.paycore.ms_payments.infrastructure.adapters.out.transbank;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "transbank.webpay")
public record TransbankProperties(
        String environment,
        String commerceCode,
        String apiKeySecret,
        String baseUrl,
        Integer connectTimeoutMs,
        Integer readTimeoutMs) {
}

package com.paycore.ms_payments.infrastructure.adapters.out.transbank;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(TransbankProperties.class)
public class TransbankClientConfig {

    @Bean
    public RestClient transbankRestClient(TransbankProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader("Tbk-Api-Key-Id", properties.commerceCode())
                .defaultHeader("Tbk-Api-Key-Secret", properties.apiKeySecret())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}

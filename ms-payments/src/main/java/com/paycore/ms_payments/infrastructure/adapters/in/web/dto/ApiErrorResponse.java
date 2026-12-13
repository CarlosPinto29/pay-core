package com.paycore.ms_payments.infrastructure.adapters.in.web.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details) {
}

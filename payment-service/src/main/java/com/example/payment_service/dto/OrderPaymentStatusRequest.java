package com.example.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record OrderPaymentStatusRequest(
        @Schema(description = "Payment ID", example = "1") Integer paymentId,
        @Schema(description = "Payment status", example = "PAID") String paymentStatus
) { }

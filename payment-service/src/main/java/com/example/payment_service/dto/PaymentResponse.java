package com.example.payment_service.dto;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        @Schema(description = "Payment ID", example = "1") Integer paymentId,
        @Schema(description = "Order ID", example = "5") Integer orderId,
        @Schema(description = "Customer ID", example = "1") Integer customerId,
        @Schema(description = "Payment amount", example = "250.00") BigDecimal amount,
        @Schema(description = "Payment method", example = "CARD") PaymentMethod method,
        @Schema(description = "Payment status", example = "PAID") PaymentStatus status,
        @Schema(description = "Simulated gateway reference", example = "SIM-123e4567-e89b-12d3-a456-426614174000") String gatewayRef,
        @Schema(description = "Creation timestamp", example = "2026-12-13T10:00:00") LocalDateTime createdAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getPaymentId(), p.getOrderId(), p.getCustomerId(), p.getAmount(),
                p.getMethod(), p.getStatus(), p.getGatewayRef(), p.getCreatedAt());
    }
}

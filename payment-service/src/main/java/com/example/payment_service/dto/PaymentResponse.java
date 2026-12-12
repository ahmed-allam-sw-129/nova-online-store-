package com.example.payment_service.dto;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Integer paymentId,
        Integer orderId,
        Integer customerId,
        BigDecimal amount,
        PaymentMethod method,
        PaymentStatus status,
        String gatewayRef,
        LocalDateTime createdAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getPaymentId(), p.getOrderId(), p.getCustomerId(), p.getAmount(),
                p.getMethod(), p.getStatus(), p.getGatewayRef(), p.getCreatedAt());
    }
}

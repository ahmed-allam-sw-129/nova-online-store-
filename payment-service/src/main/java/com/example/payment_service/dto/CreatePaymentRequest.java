package com.example.payment_service.dto;

import com.example.payment_service.entity.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull(message = "orderId is required")
        @Positive(message = "orderId must be positive")
        @Schema(example = "5")
        Integer orderId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "amount must be greater than 0")
        @Digits(integer = 8, fraction = 2, message = "amount must have at most 8 integer and 2 decimal digits")
        @Schema(example = "250.00")
        BigDecimal amount,

        @NotNull(message = "method is required")
        @Schema(example = "CARD", allowableValues = {"CARD", "CASH_ON_DELIVERY", "WALLET"})
        PaymentMethod method,

        @Schema(description = "Testing only: force the simulated gateway to fail", example = "false")
        Boolean simulateFailure
) { }

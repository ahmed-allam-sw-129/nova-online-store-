package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatusUpdateRequest {

	@Schema(description = "Payment ID", example = "5")
	private Integer paymentId;

	@Schema(description = "New payment status", example = "REFUNDED", allowableValues = {"PENDING", "PAID", "FAILED", "REFUNDED"})
	@NotBlank(message = "paymentStatus is required")
	private String paymentStatus;
}

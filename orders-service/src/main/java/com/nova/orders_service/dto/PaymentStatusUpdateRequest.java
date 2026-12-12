package com.nova.orders_service.dto;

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

	private Integer paymentId;

	@NotBlank(message = "paymentStatus is required")
	private String paymentStatus;
}

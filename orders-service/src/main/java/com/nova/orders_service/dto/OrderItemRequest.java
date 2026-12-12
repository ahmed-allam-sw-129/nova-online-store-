package com.nova.orders_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

	@NotNull(message = "productId is required")
	@Positive(message = "productId must be positive")
	private Integer productId;

	@NotNull(message = "quantity is required")
	@Min(value = 1, message = "quantity must be at least 1")
	private Integer quantity;
}

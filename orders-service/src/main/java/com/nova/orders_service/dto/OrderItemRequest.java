package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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

	@Schema(description = "Product ID", example = "1")
	@NotNull(message = "productId is required")
	@Positive(message = "productId must be positive")
	private Integer productId;

	@Schema(description = "Quantity to order", example = "2")
	@NotNull(message = "quantity is required")
	@Min(value = 1, message = "quantity must be at least 1")
	private Integer quantity;
}

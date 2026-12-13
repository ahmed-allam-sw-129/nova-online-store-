package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {

	@Schema(description = "Target order status", example = "shipped", allowableValues = {"pending", "processing", "shipped", "delivered", "cancelled"})
	@NotBlank(message = "status is required")
	@Pattern(
			regexp = "^(pending|processing|shipped|delivered|cancelled)$",
			message = "status must be one of: pending, processing, shipped, delivered, cancelled"
	)
	private String status;
}

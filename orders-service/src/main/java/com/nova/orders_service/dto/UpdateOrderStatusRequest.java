package com.nova.orders_service.dto;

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

	@NotBlank(message = "status is required")
	@Pattern(
			regexp = "^(pending|processing|shipped|delivered|cancelled)$",
			message = "status must be one of: pending, processing, shipped, delivered, cancelled"
	)
	private String status;
}

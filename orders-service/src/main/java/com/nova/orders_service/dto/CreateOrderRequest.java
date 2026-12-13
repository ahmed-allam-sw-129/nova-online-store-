package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

	@Schema(description = "Shipping address ID", example = "1")
	@NotNull(message = "addressId is required")
	@Positive(message = "addressId must be positive")
	private Integer addressId;

	@Schema(description = "Order line items")
	@NotEmpty(message = "items must not be empty")
	@Valid
	private List<OrderItemRequest> items;

	@Schema(description = "Payment method", example = "card", allowableValues = {"card", "cash_on_delivery", "wallet"})
	@Pattern(
			regexp = "^(card|cash_on_delivery|wallet)$",
			message = "paymentMethod must be one of: card, cash_on_delivery, wallet"
	)
	private String paymentMethod = "cash_on_delivery";

	public String getEffectivePaymentMethod() {
		return paymentMethod == null ? "cash_on_delivery" : paymentMethod;
	}
}

package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {

	@Schema(description = "Order item ID", example = "1")
	private Integer orderItemId;

	@Schema(description = "Product ID", example = "1")
	private Integer productId;

	@Schema(description = "Product name snapshot", example = "Studio Wireless Headphones")
	private String productName;

	@Schema(description = "Unit price snapshot", example = "129.00")
	private BigDecimal unitPrice;

	@Schema(description = "Ordered quantity", example = "2")
	private Integer quantity;
}

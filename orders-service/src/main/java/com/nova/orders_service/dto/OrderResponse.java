package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
public class OrderResponse {

	@Schema(description = "Order ID", example = "1")
	private Integer orderId;

	@Schema(description = "Unique order reference", example = "NOVA-751C27D9")
	private String orderReference;

	@Schema(description = "Customer ID", example = "1")
	private Integer customerId;

	@Schema(description = "Shipping address ID", example = "1")
	private Integer addressId;

	@Schema(description = "Items subtotal", example = "258.00")
	private BigDecimal subtotal;

	@Schema(description = "Computed shipping fee ($0 when subtotal >= $75)", example = "0.00")
	private BigDecimal shippingFee;

	@Schema(description = "Grand total", example = "258.00")
	private BigDecimal total;

	@Schema(description = "Order lifecycle status", example = "processing")
	private String status;

	@Schema(description = "Admin ID who last updated the order", example = "1")
	private Integer updatedBy;

	@Schema(description = "Order creation timestamp", example = "2026-12-13T10:00:00")
	private LocalDateTime createdAt;

	@Schema(description = "Order line items")
	private List<OrderItemResponse> items;
}

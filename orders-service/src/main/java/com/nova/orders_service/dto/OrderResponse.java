package com.nova.orders_service.dto;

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

	private Integer orderId;
	private String orderReference;
	private Integer customerId;
	private Integer addressId;
	private BigDecimal subtotal;
	private BigDecimal shippingFee;
	private BigDecimal total;
	private String status;
	private Integer updatedBy;
	private LocalDateTime createdAt;
	private List<OrderItemResponse> items;
}

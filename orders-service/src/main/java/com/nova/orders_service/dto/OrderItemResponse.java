package com.nova.orders_service.dto;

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

	private Integer orderItemId;
	private Integer productId;
	private String productName;
	private BigDecimal unitPrice;
	private Integer quantity;
}

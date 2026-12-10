package com.nova.orders_service.client.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockUpdateRequest {

	/**
	 * Signed delta applied to product stock: negative to deduct, positive to restore.
	 */
	private Integer quantityChange;
}

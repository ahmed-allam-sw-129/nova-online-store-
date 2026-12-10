package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.ProductDto;

public interface ProductClient {

	ProductDto getProduct(Integer productId);

	/**
	 * Adjusts product stock by {@code quantityChange} (negative to deduct, positive to restore).
	 */
	void adjustStock(Integer productId, int quantityChange);
}

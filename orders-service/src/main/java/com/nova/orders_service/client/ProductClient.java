package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.ProductDto;

public interface ProductClient {

	ProductDto getProduct(Integer productId);

	void adjustStock(Integer productId, int quantityChange);
}

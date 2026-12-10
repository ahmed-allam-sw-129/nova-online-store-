package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.ProductDto;
import com.nova.orders_service.exception.ConflictException;
import com.nova.orders_service.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * In-memory mock of {@link ProductClient} for standalone local development and Postman testing.
 */
@Component
@ConditionalOnProperty(name = "app.clients.mock", havingValue = "true")
public class MockProductClient implements ProductClient {

	private final Map<Integer, ProductDto> catalog = new ConcurrentHashMap<>();

	public MockProductClient() {
		seedDefaultProducts();
	}

	private void seedDefaultProducts() {
		catalog.put(1, new ProductDto(1, "Wireless Mouse", new BigDecimal("25.00"), 50));
		catalog.put(2, new ProductDto(2, "Mechanical Keyboard", new BigDecimal("55.00"), 30));
		catalog.put(3, new ProductDto(3, "USB-C Hub", new BigDecimal("40.00"), 40));
		catalog.put(4, new ProductDto(4, "27-inch Monitor", new BigDecimal("199.99"), 15));
		catalog.put(5, new ProductDto(5, "Laptop Stand", new BigDecimal("30.00"), 25));
	}

	@Override
	public ProductDto getProduct(Integer productId) {
		ProductDto product = catalog.get(productId);
		if (product == null) {
			throw new ResourceNotFoundException("Product not found with id: " + productId);
		}
		synchronized (product) {
			return new ProductDto(
					product.getProductId(),
					product.getProductName(),
					product.getPrice(),
					product.getStock()
			);
		}
	}

	@Override
	public void adjustStock(Integer productId, int quantityChange) {
		ProductDto product = catalog.get(productId);
		if (product == null) {
			throw new ResourceNotFoundException("Product not found with id: " + productId);
		}
		synchronized (product) {
			int updatedStock = product.getStock() + quantityChange;
			if (updatedStock < 0) {
				throw new ConflictException(
						"Insufficient stock for product " + product.getProductName()
								+ " (available: " + product.getStock() + ")"
				);
			}
			product.setStock(updatedStock);
		}
	}
}

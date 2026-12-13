package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.ProductDto;
import com.nova.orders_service.client.dto.StockUpdateRequest;
import com.nova.orders_service.exception.ConflictException;
import com.nova.orders_service.exception.ExternalServiceException;
import com.nova.orders_service.exception.ResourceNotFoundException;
import com.nova.orders_service.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@ConditionalOnProperty(name = "app.clients.mock", havingValue = "false", matchIfMissing = true)
public class RestProductClient implements ProductClient {

	private final RestClient restClient;
	private final ServiceTokenProvider serviceTokenProvider;

	public RestProductClient(
			@Qualifier(ClientConfig.LOAD_BALANCED_BUILDER) RestClient.Builder restClientBuilder,
			@Value("${app.clients.admin-service.base-url}") String baseUrl,
			ServiceTokenProvider serviceTokenProvider
	) {
		this.restClient = restClientBuilder.baseUrl(baseUrl).build();
		this.serviceTokenProvider = serviceTokenProvider;
	}

	@Override
	public ProductDto getProduct(Integer productId) {
		String authorization = currentAuthorizationHeader();
		try {
			ProductDto product = restClient.get()
					.uri("/api/admin/products/{id}", productId)
					.headers(headers -> {
						if (authorization != null) {
							headers.set("Authorization", authorization);
						}
					})
					.retrieve()
					.body(ProductDto.class);
			if (product == null) {
				throw new ExternalServiceException("Empty response from admin-service for product " + productId);
			}
			return product;
		} catch (RestClientResponseException ex) {
			if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
				throw new ResourceNotFoundException("Product not found with id: " + productId);
			}
			throw new ExternalServiceException("Admin service error while fetching product " + productId + ": " + ex.getStatusCode());
		} catch (ResourceAccessException ex) {
			throw new ExternalServiceException("Unable to reach admin-service: " + ex.getMessage());
		}
	}

	@Override
	public void adjustStock(Integer productId, int quantityChange) {
		try {
			restClient.put()
					.uri("/api/admin/products/{id}/stock", productId)
					.header("Authorization", serviceTokenProvider.bearerToken())
					.body(new StockUpdateRequest(quantityChange))
					.retrieve()
					.toBodilessEntity();
		} catch (RestClientResponseException ex) {
			if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
				throw new ResourceNotFoundException("Product not found with id: " + productId);
			}
			if (ex.getStatusCode() == HttpStatus.CONFLICT || ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
				throw new ConflictException("Unable to adjust stock for product " + productId);
			}
			throw new ExternalServiceException("Admin service error while updating stock for product " + productId);
		} catch (ResourceAccessException ex) {
			throw new ExternalServiceException("Unable to reach admin-service: " + ex.getMessage());
		}
	}

	private String currentAuthorizationHeader() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
			return attrs.getRequest().getHeader("Authorization");
		}
		return null;
	}
}

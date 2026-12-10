package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;
import com.nova.orders_service.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@ConditionalOnProperty(name = "app.clients.mock", havingValue = "false", matchIfMissing = true)
public class RestPaymentClient implements PaymentClient {

	private final RestClient restClient;

	public RestPaymentClient(
			@Qualifier(ClientConfig.LOAD_BALANCED_BUILDER) RestClient.Builder restClientBuilder,
			@Value("${app.clients.payment-service.base-url}") String baseUrl
	) {
		this.restClient = restClientBuilder.baseUrl(baseUrl).build();
	}

	@Override
	public PaymentResponse processPayment(PaymentRequest request) {
		try {
			PaymentResponse response = restClient.post()
					.uri("/api/payments/")
					.body(request)
					.retrieve()
					.body(PaymentResponse.class);
			if (response == null || response.getPaymentStatus() == null) {
				throw new ExternalServiceException("Invalid response from payment-service");
			}
			return response;
		} catch (RestClientResponseException ex) {
			throw new ExternalServiceException("Payment service returned error: " + ex.getStatusCode());
		} catch (ResourceAccessException ex) {
			throw new ExternalServiceException("Unable to reach payment-service: " + ex.getMessage());
		}
	}
}

package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;
import com.nova.orders_service.exception.ExternalServiceException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@ConditionalOnProperty(name = "app.clients.payment-mock", havingValue = "false", matchIfMissing = true)
public class RestPaymentClient implements PaymentClient {

	private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
			new ParameterizedTypeReference<>() { };

	private final RestClient restClient;

	public RestPaymentClient(
			@Qualifier(ClientConfig.LOAD_BALANCED_BUILDER) RestClient.Builder restClientBuilder,
			@Value("${app.clients.payment-service.base-url}") String baseUrl
	) {
		this.restClient = restClientBuilder.baseUrl(baseUrl).build();
	}

	@Override
	public PaymentResponse processPayment(PaymentRequest request) {

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("orderId", request.getOrderId());
		body.put("amount", request.getAmount());
		body.put("method", request.getMethod() == null ? null : request.getMethod().toUpperCase(Locale.ROOT));

		String authorization = currentAuthorizationHeader();
		try {
			Map<String, Object> response = restClient.post()
					.uri("/api/payments")
					.headers(headers -> {
						if (authorization != null) {
							headers.set("Authorization", authorization);
						}
					})
					.body(body)
					.retrieve()
					.body(MAP_TYPE);
			if (response == null || response.get("status") == null) {
				throw new ExternalServiceException("Invalid response from payment-service");
			}
			Integer paymentId = response.get("paymentId") instanceof Number n ? n.intValue() : null;

			String status = String.valueOf(response.get("status")).toLowerCase(Locale.ROOT);
			return new PaymentResponse(paymentId, status);
		} catch (RestClientResponseException ex) {
			throw new ExternalServiceException("Payment service returned error: " + ex.getStatusCode());
		} catch (ResourceAccessException ex) {
			throw new ExternalServiceException("Unable to reach payment-service: " + ex.getMessage());
		}
	}

	private String currentAuthorizationHeader() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
			return attrs.getRequest().getHeader("Authorization");
		}
		return null;
	}
}

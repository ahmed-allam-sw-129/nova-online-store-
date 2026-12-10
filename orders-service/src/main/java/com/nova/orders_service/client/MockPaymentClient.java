package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * In-memory mock of {@link PaymentClient} for standalone local development and Postman testing.
 */
@Component
@ConditionalOnProperty(name = "app.clients.mock", havingValue = "true")
public class MockPaymentClient implements PaymentClient {

	private final AtomicInteger paymentSequence = new AtomicInteger(1000);
	private final String configuredOutcome;

	public MockPaymentClient(
			@Value("${app.clients.mock.payment-outcome:paid}") String configuredOutcome
	) {
		this.configuredOutcome = configuredOutcome;
	}

	@Override
	public PaymentResponse processPayment(PaymentRequest request) {
		String outcome = "failed".equalsIgnoreCase(configuredOutcome) ? "failed" : "paid";
		return new PaymentResponse(paymentSequence.incrementAndGet(), outcome);
	}
}

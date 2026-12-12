package com.nova.orders_service.client;

import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;

public interface PaymentClient {

	PaymentResponse processPayment(PaymentRequest request);
}

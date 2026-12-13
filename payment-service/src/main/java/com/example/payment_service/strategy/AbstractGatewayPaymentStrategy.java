package com.example.payment_service.strategy;

import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;
import com.example.payment_service.service.GatewayResult;
import com.example.payment_service.service.PaymentGateway;

abstract class AbstractGatewayPaymentStrategy implements PaymentStrategy {

    private final PaymentGateway gateway;

    protected AbstractGatewayPaymentStrategy(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void process(Payment payment, CreatePaymentRequest request) {
        GatewayResult result = gateway.charge(
                request.amount(),
                supportedMethod(),
                Boolean.TRUE.equals(request.simulateFailure())
        );
        payment.setStatus(result.success() ? PaymentStatus.PAID : PaymentStatus.FAILED);
        payment.setGatewayRef(result.reference());
    }
}

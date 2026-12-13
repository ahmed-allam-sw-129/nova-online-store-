package com.example.payment_service.strategy;

import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class CashOnDeliveryPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CASH_ON_DELIVERY;
    }

    @Override
    public void process(Payment payment, CreatePaymentRequest request) {
        payment.setStatus(PaymentStatus.PENDING);
    }
}

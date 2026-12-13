package com.example.payment_service.strategy;

import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;

public interface PaymentStrategy {

    PaymentMethod supportedMethod();

    void process(Payment payment, CreatePaymentRequest request);
}

package com.example.payment_service.service;

import com.example.payment_service.entity.PaymentMethod;

import java.math.BigDecimal;

public interface PaymentGateway {
    GatewayResult charge(BigDecimal amount, PaymentMethod method, boolean forceFailure);
}

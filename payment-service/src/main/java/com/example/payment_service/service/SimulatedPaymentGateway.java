package com.example.payment_service.service;

import com.example.payment_service.entity.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    @Override
    public GatewayResult charge(BigDecimal amount, PaymentMethod method, boolean forceFailure) {
        String ref = "SIM-" + UUID.randomUUID();
        return new GatewayResult(!forceFailure, ref);
    }
}

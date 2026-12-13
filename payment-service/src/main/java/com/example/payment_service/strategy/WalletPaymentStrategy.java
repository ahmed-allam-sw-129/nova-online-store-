package com.example.payment_service.strategy;

import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.service.PaymentGateway;
import org.springframework.stereotype.Component;

@Component
public class WalletPaymentStrategy extends AbstractGatewayPaymentStrategy {

    public WalletPaymentStrategy(PaymentGateway gateway) {
        super(gateway);
    }

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.WALLET;
    }
}

package com.example.payment_service.strategy;

import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentStrategyFactory {

    private final Map<PaymentMethod, PaymentStrategy> strategies;

    public PaymentStrategyFactory(List<PaymentStrategy> strategyList) {
        Map<PaymentMethod, PaymentStrategy> map = new EnumMap<>(PaymentMethod.class);
        for (PaymentStrategy strategy : strategyList) {
            map.put(strategy.supportedMethod(), strategy);
        }
        this.strategies = map;
    }

    public PaymentStrategy getStrategy(PaymentMethod method) {
        PaymentStrategy strategy = method == null ? null : strategies.get(method);
        if (strategy == null) {
            throw new BusinessRuleException("Unsupported payment method: " + method);
        }
        return strategy;
    }
}

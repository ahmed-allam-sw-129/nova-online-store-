package com.example.payment_service.entity;

public enum PaymentMethod {
    CARD("card"),
    CASH_ON_DELIVERY("cash_on_delivery"),
    WALLET("wallet");

    private final String dbValue;

    PaymentMethod(String dbValue) { this.dbValue = dbValue; }

    public String getDbValue() { return dbValue; }

    public static PaymentMethod fromDb(String value) {
        for (PaymentMethod m : values()) {
            if (m.dbValue.equalsIgnoreCase(value)) return m;
        }
        throw new IllegalArgumentException("Unknown payment method: " + value);
    }
}

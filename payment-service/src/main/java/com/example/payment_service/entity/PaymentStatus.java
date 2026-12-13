package com.example.payment_service.entity;

public enum PaymentStatus {
    PENDING("pending"),
    PAID("paid"),
    FAILED("failed"),
    REFUNDED("refunded");

    private final String dbValue;

    PaymentStatus(String dbValue) { this.dbValue = dbValue; }

    public String getDbValue() { return dbValue; }

    public static PaymentStatus fromDb(String value) {
        for (PaymentStatus s : values()) {
            if (s.dbValue.equalsIgnoreCase(value)) return s;
        }
        throw new IllegalArgumentException("Unknown payment status: " + value);
    }
}

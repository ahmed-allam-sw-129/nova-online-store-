package com.example.payment_service.dto;

public record OrderPaymentStatusRequest(Integer paymentId, String paymentStatus) { }

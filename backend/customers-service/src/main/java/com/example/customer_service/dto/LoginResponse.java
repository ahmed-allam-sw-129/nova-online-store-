package com.example.customer_service.dto;

public record LoginResponse(
        String token,
        String tokenType,
        CustomerResponse customer) {}
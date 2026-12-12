package com.example.customer_service.dto;

import com.example.customer_service.entity.Customer;
import java.time.LocalDateTime;

public record CustomerResponse(
        Integer id,
        String name,
        String email,
        String phone,
        boolean active,
        LocalDateTime createdAt) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getName(),
                c.getEmail(),
                c.getPhone(),
                c.isActive(),
                c.getCreatedAt());
    }
}
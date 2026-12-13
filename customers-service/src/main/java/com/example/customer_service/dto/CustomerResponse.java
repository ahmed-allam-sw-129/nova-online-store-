package com.example.customer_service.dto;

import com.example.customer_service.entity.Customer;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Customer profile response")
public record CustomerResponse(
        @Schema(description = "Customer ID", example = "1")
        Integer id,
        @Schema(description = "Full name", example = "Sara Ahmed")
        String name,
        @Schema(description = "Email address", example = "sara@nova.store")
        String email,
        @Schema(description = "Phone number", example = "+201012345678")
        String phone,
        @Schema(description = "Whether account is active", example = "true")
        boolean active,
        @Schema(description = "Creation timestamp", example = "2026-12-12T10:15:30")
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

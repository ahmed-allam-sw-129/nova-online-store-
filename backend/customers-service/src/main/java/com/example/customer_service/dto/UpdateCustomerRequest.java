package com.example.customer_service.dto;

import jakarta.validation.constraints.*;

public record UpdateCustomerRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 255, message = "Name must be 2 to 255 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        @Size(max = 255)
        String email,

        @Size(max = 50, message = "Phone is too long")
        String phone) {}
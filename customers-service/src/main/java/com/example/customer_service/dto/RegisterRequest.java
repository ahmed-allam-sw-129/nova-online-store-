package com.example.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Customer registration payload")
public record RegisterRequest(
        @Schema(description = "Full name", example = "Sara Ahmed")
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 255, message = "Name must be 2 to 255 characters")
        String name,

        @Schema(description = "Unique email address", example = "sara@nova.store")
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        @Size(max = 255)
        String email,

        @Schema(description = "Phone number", example = "+201012345678")
        @Size(max = 50, message = "Phone is too long")
        String phone,

        @Schema(description = "Account password (8-72 characters)", example = "Admin@12345")
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
        String password) {}

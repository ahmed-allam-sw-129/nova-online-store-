package com.example.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Customer login credentials")
public record LoginRequest(
        @Schema(description = "Registered email address", example = "sara@nova.store")
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        String email,

        @Schema(description = "Account password", example = "Admin@12345")
        @NotBlank(message = "Password is required")
        String password) {}

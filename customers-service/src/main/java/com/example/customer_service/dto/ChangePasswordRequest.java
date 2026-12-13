package com.example.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Payload to change customer password")
public record ChangePasswordRequest(
        @Schema(description = "Current password", example = "Admin@12345")
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @Schema(description = "New password (8-72 characters, different from current)", example = "NewPass@12345")
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
        String newPassword) {}

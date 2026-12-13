package com.example.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Customer authentication response containing JWT token")
public record LoginResponse(
        @Schema(description = "Signed JWT token", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,
        @Schema(description = "Token type", example = "Bearer")
        String tokenType,
        @Schema(description = "Authenticated customer profile")
        CustomerResponse customer) {}

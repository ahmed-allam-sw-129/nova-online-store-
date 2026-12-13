package com.example.payment_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

public record ErrorResponse(
        @Schema(description = "HTTP status code", example = "400") int status,
        @Schema(description = "Error summary message", example = "Validation failed") String message,
        @Schema(description = "Field-level validation errors", example = "{}") Map<String, String> errors
) {
    public ErrorResponse(int status, String message) {
        this(status, message, Map.of());
    }
}

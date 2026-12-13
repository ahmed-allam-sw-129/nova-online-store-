package com.example.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

public record ErrorResponse(
        @Schema(example = "400") int status,
        @Schema(example = "Validation failed") String message,
        @Schema(example = "{}") Map<String, String> errors
) {
    public ErrorResponse(int status, String message) {
        this(status, message, Map.of());
    }
}

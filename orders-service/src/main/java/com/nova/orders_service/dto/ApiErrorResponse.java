package com.nova.orders_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponse {

	@Schema(description = "HTTP status code", example = "400")
	private int status;

	@Schema(description = "Error summary message", example = "Validation failed")
	private String message;

	@Schema(description = "Field-level validation errors", example = "{}")
	private Map<String, String> errors;
}

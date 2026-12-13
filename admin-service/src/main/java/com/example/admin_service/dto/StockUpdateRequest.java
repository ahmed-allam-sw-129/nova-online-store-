package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to increment or decrement product stock")
public class StockUpdateRequest {

    @Schema(description = "Positive to add stock, negative to deduct stock", example = "-2")
    @NotNull(message = "quantityChange is required")
    private Integer quantityChange;
}

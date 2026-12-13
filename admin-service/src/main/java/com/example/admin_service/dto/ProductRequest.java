package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload to create or update a product")
public class ProductRequest {

        @Schema(description = "Category ID", example = "1")
        @NotNull(message = "Category ID is required")
        private Integer categoryId;

        @Schema(description = "Product name", example = "Wireless Mouse")
        @NotBlank(message = "Product name is required")
        @Size(max = 150, message = "Product name must not exceed 150 characters")
        private String name;

        @Schema(description = "Product description", example = "Ergonomic wireless optical mouse")
        private String description;

        @Schema(description = "Current selling price", example = "49.99")
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Price must be >= 0")
        @Digits(integer = 8, fraction = 2, message = "Invalid price format")
        private BigDecimal price;

        @Schema(description = "Original price before discount (must be >= price)", example = "69.99")
        @DecimalMin(value = "0.0", inclusive = true, message = "Old price must be >= 0")
        @Digits(integer = 8, fraction = 2, message = "Invalid old price format")
        private BigDecimal oldPrice;

        @Schema(description = "Product image URL or path", example = "/images/mouse.jpg")
        @NotBlank(message = "Image URL is required")
        @Size(max = 255, message = "Image URL must not exceed 255 characters")
        private String imageUrl;

        @Schema(description = "Optional promotional badge", example = "Sale", allowableValues = { "Best seller", "Sale",
                        "New" })
        @Pattern(regexp = "^(Best seller|Sale|New)$", message = "Badge must be one of: Best seller, Sale, New")
        private String badge;

        @Schema(description = "Available stock units", example = "25")
        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity must be >= 0")
        private Integer stockQuantity;

        @Schema(description = "Whether the product is active and purchasable", example = "true")
        private Boolean isActive;
}

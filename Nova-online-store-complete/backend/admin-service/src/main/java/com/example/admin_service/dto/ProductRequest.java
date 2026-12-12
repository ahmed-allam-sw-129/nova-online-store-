package com.example.admin_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

        @NotNull(message = "Category ID is required")
        private Integer categoryId;

        @NotBlank(message = "Product name is required")
        @Size(max = 150, message = "Product name must not exceed 150 characters")
        private String name;

        private String description;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Price must be >= 0")
        @Digits(integer = 8, fraction = 2, message = "Invalid price format")
        private BigDecimal price;

        @DecimalMin(value = "0.0", inclusive = true, message = "Old price must be >= 0")
        @Digits(integer = 8, fraction = 2, message = "Invalid old price format")
        private BigDecimal oldPrice;

        @NotBlank(message = "Image URL is required")
        @Size(max = 255, message = "Image URL must not exceed 255 characters")
        private String imageUrl;

        @Pattern(
                regexp = "^(Best seller|Sale|New)$",
                message = "Badge must be one of: Best seller, Sale, New"
        )
        private String badge;

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity must be >= 0")
        private Integer stockQuantity;

        private Boolean isActive;
}
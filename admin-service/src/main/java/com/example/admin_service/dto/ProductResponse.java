package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product details response")
public class ProductResponse {
    @Schema(description = "Product ID", example = "1")
    private Integer productId;
    @Schema(description = "Category ID", example = "1")
    private Integer categoryId;
    @Schema(description = "Category name", example = "Electronics")
    private String categoryName;
    @Schema(description = "Product name", example = "Wireless Mouse")
    private String name;
    @Schema(description = "Product description", example = "Ergonomic wireless optical mouse")
    private String description;
    @Schema(description = "Current selling price", example = "49.99")
    private BigDecimal price;
    @Schema(description = "Original price before discount", example = "69.99")
    private BigDecimal oldPrice;
    @Schema(description = "Product image URL or path", example = "/images/mouse.jpg")
    private String imageUrl;
    @Schema(description = "Promotional badge", example = "Sale")
    private String badge;
    @Schema(description = "Available stock units", example = "25")
    private Integer stockQuantity;
    @Schema(description = "Whether the product is active", example = "true")
    private Boolean isActive;
    @Schema(description = "ID of admin who created the product", example = "1")
    private Integer createdByAdminId;
    @Schema(description = "Creation timestamp", example = "2026-12-12T10:15:30")
    private LocalDateTime createdAt;
}

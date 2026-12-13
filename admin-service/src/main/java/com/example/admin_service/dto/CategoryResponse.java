package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Category details response")
public class CategoryResponse {
    @Schema(description = "Category ID", example = "1")
    private Integer categoryId;
    @Schema(description = "Category name", example = "Electronics")
    private String name;
    @Schema(description = "Category image URL or path", example = "/images/electronics.jpg")
    private String imageUrl;
    @Schema(description = "ID of admin who created the category", example = "1")
    private Integer createdByAdminId;
    @Schema(description = "Name of admin who created the category", example = "System Admin")
    private String createdByAdminName;
    @Schema(description = "Creation timestamp", example = "2026-12-12T10:15:30")
    private LocalDateTime createdAt;
}

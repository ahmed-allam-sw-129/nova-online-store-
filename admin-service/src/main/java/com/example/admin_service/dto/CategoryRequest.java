package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload to create or update a category")
public class CategoryRequest {

        @Schema(description = "Unique category name", example = "Electronics")
        @NotBlank(message = "Category name is required")
        @Size(max = 80, message = "Category name must not exceed 80 characters")
        private String name;

        @Schema(description = "Optional category image URL or path", example = "/images/electronics.jpg")
        @Size(max = 255, message = "Image URL must not exceed 255 characters")
        private String imageUrl;
}

package com.example.admin_service.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {
    private Integer categoryId;
    private String name;
    private String imageUrl;
    private Integer createdByAdminId;
    private String createdByAdminName;
    private LocalDateTime createdAt;
}
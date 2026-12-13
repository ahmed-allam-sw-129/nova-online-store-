package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Admin authentication response containing JWT token")
public class AuthResponse {
    @Schema(description = "Signed JWT token", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType;
    @Schema(description = "Admin ID", example = "1")
    private Integer adminId;
    @Schema(description = "Admin display name", example = "System Admin")
    private String name;
    @Schema(description = "Admin email", example = "admin@nova.store")
    private String email;
    @Schema(description = "Granted role", example = "ADMIN")
    private String role;
}

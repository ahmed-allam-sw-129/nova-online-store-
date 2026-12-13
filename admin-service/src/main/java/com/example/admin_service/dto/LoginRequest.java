package com.example.admin_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Admin login credentials")
public class LoginRequest {

    @Schema(description = "Admin email address", example = "admin@nova.store")
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "Admin password", example = "Admin@12345")
    @NotBlank(message = "Password is required")
    private String password;
}

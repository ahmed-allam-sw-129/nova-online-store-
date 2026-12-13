package com.example.admin_service.service;

import com.example.admin_service.dto.AuthResponse;
import com.example.admin_service.dto.LoginRequest;
import com.example.admin_service.entity.Admin;
import com.example.admin_service.exception.BadRequestException;
import com.example.admin_service.exception.ForbiddenException;
import com.example.admin_service.exception.UnauthorizedException;
import com.example.admin_service.repository.AdminRepository;
import com.example.admin_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        Admin admin = adminRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!Boolean.TRUE.equals(admin.getIsActive())) {
            throw new ForbiddenException("Admin account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtService.generateToken(admin.getEmail(), admin.getAdminId(), "ADMIN");

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .adminId(admin.getAdminId())
                .name(admin.getName())
                .email(admin.getEmail())
                .role("ADMIN")
                .build();
    }

    public Admin getCurrentAdminByEmail(String email) {
        return adminRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Authenticated admin not found"));
    }
}

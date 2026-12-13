package com.example.payment_service.security;

public record AuthUser(Integer userId, String role) {
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}

package com.example.payment_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public AuthUser toAuthUser(Claims claims) {
        Integer userId = extractUserId(claims);
        String role = claims.get("role", String.class);
        if (role == null) {
            throw new IllegalArgumentException("Token has no role claim");
        }
        role = role.toUpperCase();
        if (role.startsWith("ROLE_")) role = role.substring(5);
        return new AuthUser(userId, role);
    }

    private Integer extractUserId(Claims claims) {
        Object id = claims.get("userId");
        if (id instanceof Number n) return n.intValue();
        Object adminId = claims.get("adminId");
        if (adminId instanceof Number n) return n.intValue();
        return Integer.parseInt(claims.getSubject());
    }
}

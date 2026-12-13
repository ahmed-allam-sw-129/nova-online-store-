package com.example.admin_service.security;

import com.example.admin_service.repository.AdminRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AdminRepository adminRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtService.extractAllClaims(token);
            Date expiration = claims.getExpiration();
            if (expiration == null || !expiration.after(new Date())
                    || SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            String role = claims.get("role", String.class);
            if (role == null) {
                filterChain.doFilter(request, response);
                return;
            }
            role = role.toUpperCase();
            if (role.startsWith("ROLE_")) {
                role = role.substring(5);
            }

            if ("ADMIN".equals(role)) {
                String email = claims.get("email", String.class);
                if (email == null) {
                    email = claims.getSubject();
                }
                if (email != null) {
                    adminRepository.findByEmail(email)
                            .filter(admin -> Boolean.TRUE.equals(admin.getIsActive()))
                            .ifPresent(admin -> {
                                var authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
                                var authToken = new UsernamePasswordAuthenticationToken(
                                        admin.getEmail(),
                                        null,
                                        authorities);
                                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                                SecurityContextHolder.getContext().setAuthentication(authToken);
                            });
                }
            } else if ("CUSTOMER".equals(role)) {
                Object userId = claims.get("userId");
                String principal = userId != null ? String.valueOf(userId) : claims.getSubject();
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
                var authToken = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else if ("SERVICE".equals(role)) {
                String principal = claims.getSubject();
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_SERVICE"));
                var authToken = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception ignored) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}

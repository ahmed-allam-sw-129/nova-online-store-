package com.example.api_gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";

    private static final String UNAUTHORIZED_BODY = "{\"status\":401,\"message\":\"Unauthorized\",\"errors\":{}}";

    private final SecretKey key;

    public JwtAuthGlobalFilter(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.filter(exchange);
        }

        if (isPublicEndpoint(request)) {
            ServerHttpRequest sanitized = request.mutate()
                    .headers(headers -> {
                        headers.remove(USER_ID_HEADER);
                        headers.remove(USER_ROLE_HEADER);
                    })
                    .build();
            return chain.filter(exchange.mutate().request(sanitized).build());
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String userId;
        String role;
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(header.substring(7)).getPayload();
            userId = extractUserId(claims);
            String rawRole = claims.get("role", String.class);
            if (rawRole == null) {
                return unauthorized(exchange);
            }
            role = rawRole.toUpperCase();
            if (role.startsWith("ROLE_")) {
                role = role.substring(5);
            }
        } catch (JwtException | IllegalArgumentException e) {
            return unauthorized(exchange);
        }

        final String finalUserId = userId;
        final String finalRole = role;
        ServerHttpRequest mutated = request.mutate()
                .headers(headers -> {
                    headers.remove(USER_ID_HEADER);
                    headers.remove(USER_ROLE_HEADER);
                    headers.set(USER_ID_HEADER, finalUserId);
                    headers.set(USER_ROLE_HEADER, finalRole);
                })
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean isPublicEndpoint(ServerHttpRequest request) {
        HttpMethod method = request.getMethod();
        String path = request.getPath().value();

        if (HttpMethod.POST.equals(method)) {
            return "/api/admin/auth/login".equals(path)
                    || "/api/customers/login".equals(path)
                    || "/api/customers".equals(path)
                    || "/api/customers/".equals(path);
        }

        if (HttpMethod.GET.equals(method)) {
            return "/api/admin/products".equals(path)
                    || path.startsWith("/api/admin/products/")
                    || "/api/admin/categories".equals(path)
                    || path.startsWith("/api/admin/categories/");
        }

        return false;
    }

    private String extractUserId(Claims claims) {
        Object id = claims.get("userId");
        if (id instanceof Number n) {
            return String.valueOf(n.intValue());
        }
        Object adminId = claims.get("adminId");
        if (adminId instanceof Number n) {
            return String.valueOf(n.intValue());
        }
        return String.valueOf(Integer.parseInt(claims.getSubject()));
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = response.bufferFactory().wrap(UNAUTHORIZED_BODY.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}

package com.example.api_gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthGlobalFilterTest {

    private static final String SECRET = "nova-super-secret-key-change-me-at-least-32-chars";

    private final JwtAuthGlobalFilter filter = new JwtAuthGlobalFilter(SECRET);
    private final AtomicReference<ServerWebExchange> passedOn = new AtomicReference<>();
    private final GatewayFilterChain chain = exchange -> {
        passedOn.set(exchange);
        return Mono.empty();
    };

    private String token(String secret, Map<String, Object> claims, long expiresInMillis) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claims(claims)
                .expiration(new Date(System.currentTimeMillis() + expiresInMillis))
                .signWith(key)
                .compact();
    }

    private MockServerWebExchange get(String authorization) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get("/api/payments/my-payments")
                .header("X-User-Id", "666")
                .header("X-User-Role", "ADMIN");
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        return MockServerWebExchange.from(request.build());
    }

    private void assertRejected(MockServerWebExchange exchange) {
        filter.filter(exchange, chain).block();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(exchange.getResponse().getBodyAsString().block()).contains("\"status\":401");
        assertThat(passedOn.get()).isNull();
    }

    @Test
    void requestWithoutTokenIsRejected() {
        assertRejected(get(null));
    }

    @Test
    void garbageTokenIsRejected() {
        assertRejected(get("Bearer abc123"));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String bad = token("another-secret-another-secret-another-secret",
                Map.of("userId", 1, "role", "CUSTOMER"), 60_000);
        assertRejected(get("Bearer " + bad));
    }

    @Test
    void expiredTokenIsRejected() {
        String expired = token(SECRET, Map.of("userId", 1, "role", "CUSTOMER"), -60_000);
        assertRejected(get("Bearer " + expired));
    }

    @Test
    void validTokenAddsUserHeadersAndReplacesSpoofedOnes() {
        String jwt = token(SECRET, Map.of("userId", 5, "role", "CUSTOMER"), 60_000);
        MockServerWebExchange exchange = get("Bearer " + jwt);

        filter.filter(exchange, chain).block();

        assertThat(passedOn.get()).isNotNull();
        var headers = passedOn.get().getRequest().getHeaders();
        assertThat(headers.get("X-User-Id")).containsExactly("5");
        assertThat(headers.get("X-User-Role")).containsExactly("CUSTOMER");
        assertThat(headers.getFirst("Authorization")).isEqualTo("Bearer " + jwt);
    }

    @Test
    void numericSubjectAndRolePrefixAreAccepted() {
        String jwt = token(SECRET, Map.of("sub", "99", "role", "ROLE_admin"), 60_000);

        filter.filter(get("Bearer " + jwt), chain).block();

        var headers = passedOn.get().getRequest().getHeaders();
        assertThat(headers.getFirst("X-User-Id")).isEqualTo("99");
        assertThat(headers.getFirst("X-User-Role")).isEqualTo("ADMIN");
    }

    @Test
    void corsPreflightPassesWithoutToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.options("/api/orders").build());

        filter.filter(exchange, chain).block();

        assertThat(passedOn.get()).isNotNull();
    }

    @Test
    void publicCatalogAndAuthEndpointsPassWithoutTokenAndStripSpoofedHeaders() {
        for (MockServerHttpRequest req : new MockServerHttpRequest[] {
                MockServerHttpRequest.get("/api/admin/products").header("X-User-Id", "1").header("X-User-Role", "ADMIN").build(),
                MockServerHttpRequest.get("/api/admin/categories/1").header("X-User-Role", "ADMIN").build(),
                MockServerHttpRequest.post("/api/admin/auth/login").build(),
                MockServerHttpRequest.post("/api/customers/login").build(),
                MockServerHttpRequest.post("/api/customers").build()
        }) {
            passedOn.set(null);
            MockServerWebExchange exchange = MockServerWebExchange.from(req);
            filter.filter(exchange, chain).block();
            assertThat(passedOn.get()).isNotNull();
            assertThat(passedOn.get().getRequest().getHeaders().get("X-User-Id")).isNull();
            assertThat(passedOn.get().getRequest().getHeaders().get("X-User-Role")).isNull();
        }
    }

    @Test
    void adminIdClaimIsAcceptedForAdminTokens() {
        String jwt = token(SECRET, Map.of("sub", "admin@nova.store", "adminId", 1, "role", "ADMIN"), 60_000);

        filter.filter(get("Bearer " + jwt), chain).block();

        assertThat(passedOn.get()).isNotNull();
        var headers = passedOn.get().getRequest().getHeaders();
        assertThat(headers.getFirst("X-User-Id")).isEqualTo("1");
        assertThat(headers.getFirst("X-User-Role")).isEqualTo("ADMIN");
    }
}

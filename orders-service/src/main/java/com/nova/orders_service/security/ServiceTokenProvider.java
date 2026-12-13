package com.nova.orders_service.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class ServiceTokenProvider {

	private static final long EXPIRATION_MS = 5 * 60 * 1000L;

	private final SecretKey key;

	public ServiceTokenProvider(@Value("${app.jwt.secret}") String secret) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String bearerToken() {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + EXPIRATION_MS);
		String token = Jwts.builder()
				.subject("orders-service")
				.claim("role", "SERVICE")
				.claim("userId", 0)
				.issuedAt(now)
				.expiration(expiry)
				.signWith(key)
				.compact();
		return "Bearer " + token;
	}
}

package com.nova.orders_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class JwtHeaderFilter extends OncePerRequestFilter {

	public static final String USER_ID_HEADER = "X-User-Id";
	public static final String USER_ROLE_HEADER = "X-User-Role";

	private static final String UNAUTHORIZED_BODY = "{\"status\":401,\"message\":\"Unauthorized\",\"errors\":{}}";

	private final SecretKey key;

	public JwtHeaderFilter(String secret) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain chain
	) throws ServletException, IOException {
		String path = request.getRequestURI();
		if (HttpMethod.OPTIONS.matches(request.getMethod()) || path == null || !path.startsWith("/api/orders")) {
			chain.doFilter(request, response);
			return;
		}

		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			unauthorized(response);
			return;
		}

		String userId;
		String role;
		try {
			Claims claims = Jwts.parser()
					.verifyWith(key)
					.build()
					.parseSignedClaims(authHeader.substring(7))
					.getPayload();
			userId = extractUserId(claims);
			String rawRole = claims.get("role", String.class);
			if (rawRole == null || rawRole.isBlank()) {
				unauthorized(response);
				return;
			}
			role = rawRole.trim().toUpperCase();
			if (role.startsWith("ROLE_")) {
				role = role.substring(5);
			}
		} catch (JwtException | IllegalArgumentException ex) {
			unauthorized(response);
			return;
		}

		HttpServletRequest wrapped = new TrustedUserHeadersRequestWrapper(request, userId, role);
		chain.doFilter(wrapped, response);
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

	private void unauthorized(HttpServletResponse response) throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write(UNAUTHORIZED_BODY);
	}

	private static final class TrustedUserHeadersRequestWrapper extends HttpServletRequestWrapper {

		private final String userId;
		private final String userRole;

		private TrustedUserHeadersRequestWrapper(HttpServletRequest request, String userId, String userRole) {
			super(request);
			this.userId = userId;
			this.userRole = userRole;
		}

		@Override
		public String getHeader(String name) {
			if (USER_ID_HEADER.equalsIgnoreCase(name)) {
				return userId;
			}
			if (USER_ROLE_HEADER.equalsIgnoreCase(name)) {
				return userRole;
			}
			return super.getHeader(name);
		}

		@Override
		public Enumeration<String> getHeaders(String name) {
			if (USER_ID_HEADER.equalsIgnoreCase(name)) {
				return Collections.enumeration(List.of(userId));
			}
			if (USER_ROLE_HEADER.equalsIgnoreCase(name)) {
				return Collections.enumeration(List.of(userRole));
			}
			return super.getHeaders(name);
		}

		@Override
		public Enumeration<String> getHeaderNames() {
			List<String> names = new ArrayList<>();
			Enumeration<String> original = super.getHeaderNames();
			while (original.hasMoreElements()) {
				String next = original.nextElement();
				if (!USER_ID_HEADER.equalsIgnoreCase(next) && !USER_ROLE_HEADER.equalsIgnoreCase(next)) {
					names.add(next);
				}
			}
			names.add(USER_ID_HEADER);
			names.add(USER_ROLE_HEADER);
			return Collections.enumeration(names);
		}
	}
}

package com.nova.orders_service.config;

import com.nova.orders_service.security.JwtHeaderFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
@ConditionalOnProperty(name = "app.security.jwt.enabled", havingValue = "true", matchIfMissing = true)
public class JwtFilterConfig {

	@Bean
	public FilterRegistrationBean<JwtHeaderFilter> jwtHeaderFilterRegistration(
			@Value("${app.jwt.secret}") String secret
	) {
		FilterRegistrationBean<JwtHeaderFilter> registration = new FilterRegistrationBean<>();
		registration.setFilter(new JwtHeaderFilter(secret));
		registration.addUrlPatterns("/api/*");
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
		return registration;
	}
}

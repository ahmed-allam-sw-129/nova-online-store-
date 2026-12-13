package com.example.payment_service.config;

import feign.RequestInterceptor;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Configuration
@EnableFeignClients(basePackages = "com.example.payment_service.client")
public class FeignConfig {

    private static final List<String> FORWARDED_HEADERS = List.of("Authorization", "X-User-Id", "X-User-Role");

    @Bean
    public RequestInterceptor bearerTokenForwarder() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                for (String name : FORWARDED_HEADERS) {
                    String value = attrs.getRequest().getHeader(name);
                    if (value != null) {
                        template.header(name, value);
                    }
                }
            }
        };
    }
}

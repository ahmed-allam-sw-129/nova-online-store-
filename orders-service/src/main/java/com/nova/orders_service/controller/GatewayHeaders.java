package com.nova.orders_service.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Parameters({
        @Parameter(
                name = "X-User-Id",
                in = ParameterIn.HEADER,
                required = false,
                description = "Overwritten from the JWT by JwtHeaderFilter / API Gateway",
                schema = @Schema(type = "integer", example = "1")
        ),
        @Parameter(
                name = "X-User-Role",
                in = ParameterIn.HEADER,
                required = false,
                description = "Overwritten from the JWT by JwtHeaderFilter / API Gateway (CUSTOMER or ADMIN)",
                schema = @Schema(type = "string", allowableValues = {"CUSTOMER", "ADMIN"}, example = "CUSTOMER")
        )
})
public @interface GatewayHeaders {
}

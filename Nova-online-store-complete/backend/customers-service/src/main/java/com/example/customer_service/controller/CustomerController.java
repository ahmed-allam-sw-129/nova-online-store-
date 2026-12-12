package com.example.customer_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import com.example.customer_service.dto.*;
import com.example.customer_service.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;

@Tag(name = "Customers", description = "Customer registration, login and profile")
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @Operation(summary = "Register a new customer (public)")
    @SecurityRequirements
    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(req));
    }


    @Operation(summary = "List all customers (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<CustomerResponse> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get a customer (ADMIN or the customer themself)")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable int id) {
        return service.getById(id);
    }


    @Operation(summary = "Update a customer (ADMIN or the customer themself)")
        @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
        @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable int id,
                                   @Valid @RequestBody UpdateCustomerRequest req) {
        return service.update(id, req);
    }


    @Operation(summary = "Change password (ADMIN or the customer themself)")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(@PathVariable int id,
                                               @Valid @RequestBody ChangePasswordRequest req) {
        service.changePassword(id, req);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Deactivate a customer (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable int id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Customer login - returns a JWT")
    @SecurityRequirements
        @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    @Operation(summary = "Current customer profile (CUSTOMER)")
        @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me")
    public CustomerResponse me(Authentication auth) {
        return service.getById((Integer) auth.getPrincipal());
    }
}
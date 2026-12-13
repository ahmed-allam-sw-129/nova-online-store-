package com.example.customer_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Operation(summary = "Register a new customer", description = "Public endpoint to register a new customer account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer registered"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "409", description = "Email is already registered")
    })
    @SecurityRequirements
    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(req));
    }

    @Operation(summary = "List all customers", description = "List every customer account (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customers retrieved"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Admin role is required")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<CustomerResponse> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get a customer", description = "Return a customer profile (ADMIN or the customer themself)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable int id) {
        return service.getById(id);
    }

    @Operation(summary = "Update a customer", description = "Update customer profile details (ADMIN or the customer themself)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Access denied or customer deactivated"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "409", description = "Email already used by another customer")
    })
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable int id,
                                   @Valid @RequestBody UpdateCustomerRequest req) {
        return service.update(id, req);
    }

    @Operation(summary = "Change password", description = "Change customer password (ADMIN or the customer themself)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed, wrong current password, or same password"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Access denied or customer deactivated"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(@PathVariable int id,
                                               @Valid @RequestBody ChangePasswordRequest req) {
        service.changePassword(id, req);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Deactivate a customer", description = "Deactivate an active customer account (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Customer deactivated"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Admin role is required"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "409", description = "Customer is already deactivated")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable int id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate a customer", description = "Reactivate a deactivated customer account (ADMIN only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Customer activated"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Admin role is required"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "409", description = "Customer is already active")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public CustomerResponse activate(@PathVariable int id) {
        return service.activate(id);
    }

    @Operation(summary = "Customer login", description = "Authenticate an active customer and return a JWT bearer token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Invalid email or password"),
            @ApiResponse(responseCode = "403", description = "Customer account is deactivated")
    })
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    @Operation(summary = "Current customer profile", description = "Return the authenticated customer's profile (CUSTOMER only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile retrieved"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Customer role is required"),
            @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me")
    public CustomerResponse me(Authentication auth) {
        return service.getById((Integer) auth.getPrincipal());
    }
}

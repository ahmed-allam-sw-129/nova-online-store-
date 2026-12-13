package com.example.customer_service.service;

import com.example.customer_service.dto.*;
import com.example.customer_service.entity.Customer;
import com.example.customer_service.exception.ApiException;
import com.example.customer_service.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.customer_service.security.JwtService;

import java.util.List;

@Service
public class CustomerService {

       private final CustomerRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public CustomerService(CustomerRepository repo, PasswordEncoder encoder, JwtService jwtService) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public CustomerResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (repo.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        Customer c = new Customer();
        c.setName(req.name().trim());
        c.setEmail(email);
        c.setPhone(req.phone());
        c.setPassword(encoder.encode(req.password()));
        return CustomerResponse.from(repo.save(c));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }

    public List<CustomerResponse> getAll() {
        return repo.findAll().stream().map(CustomerResponse::from).toList();
    }

    public CustomerResponse getById(int id) {
        return CustomerResponse.from(find(id));
    }

    private Customer find(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    @Transactional
    public CustomerResponse update(int id, UpdateCustomerRequest req) {
        Customer c = find(id);
        requireActive(c);

        String email = normalize(req.email());
        if (repo.existsByEmailAndIdNot(email, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already used by another customer");
        }
        c.setName(req.name().trim());
        c.setEmail(email);
        c.setPhone(req.phone());
        return CustomerResponse.from(repo.save(c));
    }

    private void requireActive(Customer c) {
        if (!c.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Customer account is deactivated");
        }
    }

    @Transactional
    public void changePassword(int id, ChangePasswordRequest req) {
        Customer c = find(id);
        requireActive(c);

        if (!encoder.matches(req.currentPassword(), c.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (encoder.matches(req.newPassword(), c.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be different from the current one");
        }
        c.setPassword(encoder.encode(req.newPassword()));
        repo.save(c);
    }

        @Transactional
    public void deactivate(int id) {
        Customer c = find(id);
        if (!c.isActive()) {
            throw new ApiException(HttpStatus.CONFLICT, "Customer is already deactivated");
        }
        c.setActive(false);
        repo.save(c);
    }

    @Transactional
    public CustomerResponse activate(int id) {
        Customer c = find(id);
        if (c.isActive()) {
            throw new ApiException(HttpStatus.CONFLICT, "Customer is already active");
        }
        c.setActive(true);
        return CustomerResponse.from(repo.save(c));
    }

    @Transactional
    public LoginResponse login(LoginRequest req) {
        Customer c = repo.findByEmail(normalize(req.email()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (c.getPassword() == null || !encoder.matches(req.password(), c.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        requireActive(c);

        String token = jwtService.generateToken(c.getId(), c.getEmail(), "CUSTOMER");
        return new LoginResponse(token, "Bearer", CustomerResponse.from(c));
    }

}

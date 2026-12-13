package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import com.example.payment_service.exception.BusinessRuleException;
import com.example.payment_service.exception.GlobalExceptionHandler;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.security.AuthUser;
import com.example.payment_service.security.JwtAuthFilter;
import com.example.payment_service.security.JwtService;
import com.example.payment_service.security.SecurityConfig;
import com.example.payment_service.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, GlobalExceptionHandler.class})
class PaymentControllerTest {

    @Autowired MockMvc mvc;
    @MockBean PaymentService paymentService;
    @MockBean JwtService jwtService;

    private static RequestPostProcessor as(String role) {
        return authentication(new UsernamePasswordAuthenticationToken(
                new AuthUser(1, role), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    private PaymentResponse sample(PaymentStatus status) {
        return new PaymentResponse(10, 5, 1, new BigDecimal("100.00"), PaymentMethod.CARD, status,
                "SIM-1", LocalDateTime.now());
    }

    private static final String VALID_BODY = "{\"orderId\":5,\"amount\":100.00,\"method\":\"CARD\"}";

    @Test
    void create_asCustomer_returns201() throws Exception {
        when(paymentService.createPayment(any(), any())).thenReturn(sample(PaymentStatus.PAID));

        mvc.perform(post("/api/payments").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paymentId").value(10));
    }

    @Test
    void create_negativeAmount_returns400WithErrors() throws Exception {
        mvc.perform(post("/api/payments").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":5,\"amount\":-5,\"method\":\"CARD\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void create_missingFields_returns400() throws Exception {
        mvc.perform(post("/api/payments").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.orderId").exists())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.method").exists());
    }

    @Test
    void create_unknownMethod_returns400() throws Exception {
        mvc.perform(post("/api/payments").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":5,\"amount\":10,\"method\":\"BITCOIN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_duplicateOrder_returns409() throws Exception {
        when(paymentService.createPayment(any(), any()))
                .thenThrow(new BusinessRuleException("Order 5 already has an active payment"));

        mvc.perform(post("/api/payments").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void create_asAdmin_returns403() throws Exception {
        mvc.perform(post("/api/payments").with(as("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_withoutToken_returns401() throws Exception {
        mvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getById_returns200() throws Exception {
        when(paymentService.getById(anyInt(), any())).thenReturn(sample(PaymentStatus.PAID));

        mvc.perform(get("/api/payments/10").with(as("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(5));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(paymentService.getById(anyInt(), any())).thenThrow(new ResourceNotFoundException("Payment 99 not found"));

        mvc.perform(get("/api/payments/99").with(as("CUSTOMER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Payment 99 not found"));
    }

    @Test
    void getById_nonNumericId_returns400() throws Exception {
        mvc.perform(get("/api/payments/abc").with(as("CUSTOMER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByOrder_returnsList() throws Exception {
        when(paymentService.getByOrder(anyInt(), any())).thenReturn(List.of(sample(PaymentStatus.PAID)));

        mvc.perform(get("/api/payments/order/5").with(as("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentId").value(10));
    }

    @Test
    void myPayments_asCustomer_returns200() throws Exception {
        when(paymentService.getMyPayments(any())).thenReturn(List.of(sample(PaymentStatus.PAID)));

        mvc.perform(get("/api/payments/my-payments").with(as("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void myPayments_asAdmin_returns403() throws Exception {
        mvc.perform(get("/api/payments/my-payments").with(as("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void refund_asAdmin_returns200() throws Exception {
        when(paymentService.refund(10)).thenReturn(sample(PaymentStatus.REFUNDED));

        mvc.perform(put("/api/payments/10/refund").with(as("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));
    }

    @Test
    void refund_asCustomer_returns403() throws Exception {
        mvc.perform(put("/api/payments/10/refund").with(as("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void refund_notPaid_returns409() throws Exception {
        when(paymentService.refund(10)).thenThrow(new BusinessRuleException("Only PAID payments can be refunded"));

        mvc.perform(put("/api/payments/10/refund").with(as("ADMIN")))
                .andExpect(status().isConflict());
    }
}

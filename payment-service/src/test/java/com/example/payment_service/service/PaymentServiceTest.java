package com.example.payment_service.service;

import com.example.payment_service.client.OrderClient;
import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import com.example.payment_service.exception.BusinessRuleException;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.security.AuthUser;
import com.example.payment_service.strategy.CardPaymentStrategy;
import com.example.payment_service.strategy.CashOnDeliveryPaymentStrategy;
import com.example.payment_service.strategy.PaymentStrategyFactory;
import com.example.payment_service.strategy.WalletPaymentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock PaymentRepository repository;
    @Mock PaymentGateway gateway;
    @Mock OrderClient orderClient;
    PaymentService service;

    private final AuthUser customer = new AuthUser(1, "CUSTOMER");
    private final AuthUser admin = new AuthUser(99, "ADMIN");

    @BeforeEach
    void setUp() {
        PaymentStrategyFactory factory = new PaymentStrategyFactory(List.of(
                new CardPaymentStrategy(gateway),
                new WalletPaymentStrategy(gateway),
                new CashOnDeliveryPaymentStrategy()
        ));
        service = new PaymentService(repository, factory, orderClient);
    }

    private void stubSave() {
        when(repository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setPaymentId(10);
            return p;
        });
    }

    private Payment existing(PaymentStatus status) {
        Payment p = new Payment();
        p.setPaymentId(10);
        p.setOrderId(5);
        p.setCustomerId(1);
        p.setAmount(new BigDecimal("100.00"));
        p.setMethod(PaymentMethod.CARD);
        p.setStatus(status);
        return p;
    }

    private CreatePaymentRequest request(PaymentMethod method, boolean fail) {
        return new CreatePaymentRequest(5, new BigDecimal("100.00"), method, fail);
    }

    @Test
    void createPayment_card_success_isPaid() {
        when(gateway.charge(any(), eq(PaymentMethod.CARD), eq(false))).thenReturn(new GatewayResult(true, "SIM-1"));
        stubSave();

        PaymentResponse res = service.createPayment(request(PaymentMethod.CARD, false), customer);

        assertEquals(PaymentStatus.PAID, res.status());
        assertEquals("SIM-1", res.gatewayRef());
        assertEquals(1, res.customerId());
        verify(orderClient).updatePaymentStatus(eq(5), any());
    }

    @Test
    void createPayment_gatewayFails_isFailed() {
        when(gateway.charge(any(), any(), eq(true))).thenReturn(new GatewayResult(false, "SIM-2"));
        stubSave();

        PaymentResponse res = service.createPayment(request(PaymentMethod.WALLET, true), customer);

        assertEquals(PaymentStatus.FAILED, res.status());
    }

    @Test
    void createPayment_cashOnDelivery_staysPending_andSkipsGateway() {
        stubSave();

        PaymentResponse res = service.createPayment(request(PaymentMethod.CASH_ON_DELIVERY, false), customer);

        assertEquals(PaymentStatus.PENDING, res.status());
        assertNull(res.gatewayRef());
        verifyNoInteractions(gateway);
    }

    @Test
    void createPayment_orderAlreadyHasActivePayment_throwsConflict() {
        when(repository.existsByOrderIdAndStatusIn(eq(5), anyCollection())).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> service.createPayment(request(PaymentMethod.CARD, false), customer));

        verify(repository, never()).save(any());
        verifyNoInteractions(gateway);
    }

    @Test
    void createPayment_orderServiceDown_paymentStillSaved() {
        when(gateway.charge(any(), any(), anyBoolean())).thenReturn(new GatewayResult(true, "SIM-3"));
        stubSave();
        doThrow(new RuntimeException("order-service unavailable")).when(orderClient).updatePaymentStatus(any(), any());

        PaymentResponse res = assertDoesNotThrow(
                () -> service.createPayment(request(PaymentMethod.CARD, false), customer));

        assertEquals(PaymentStatus.PAID, res.status());
    }

    @Test
    void refund_paidPayment_becomesRefunded() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.PAID)));
        stubSave();

        PaymentResponse res = service.refund(10);

        assertEquals(PaymentStatus.REFUNDED, res.status());
        verify(orderClient).updatePaymentStatus(eq(5), any());
    }

    @Test
    void refund_pendingPayment_throwsConflict() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.PENDING)));

        assertThrows(BusinessRuleException.class, () -> service.refund(10));
        verify(repository, never()).save(any());
    }

    @Test
    void refund_alreadyRefunded_throwsConflict() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.REFUNDED)));

        assertThrows(BusinessRuleException.class, () -> service.refund(10));
    }

    @Test
    void refund_unknownId_throwsNotFound() {
        when(repository.findById(404)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.refund(404));
    }

    @Test
    void getById_ownPayment_ok() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.PAID)));

        assertEquals(10, service.getById(10, customer).paymentId());
    }

    @Test
    void getById_otherCustomersPayment_accessDenied() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.PAID)));

        assertThrows(AccessDeniedException.class, () -> service.getById(10, new AuthUser(2, "CUSTOMER")));
    }

    @Test
    void getById_admin_canSeeAnyPayment() {
        when(repository.findById(10)).thenReturn(Optional.of(existing(PaymentStatus.PAID)));

        assertDoesNotThrow(() -> service.getById(10, admin));
    }

    @Test
    void getByOrder_noPayments_throwsNotFound() {
        when(repository.findByOrderIdOrderByCreatedAtDesc(5)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> service.getByOrder(5, customer));
    }

    @Test
    void getByOrder_customerSeesOnlyOwnPayments() {
        Payment mine = existing(PaymentStatus.PAID);
        Payment others = existing(PaymentStatus.PAID);
        others.setCustomerId(2);
        when(repository.findByOrderIdOrderByCreatedAtDesc(5)).thenReturn(List.of(mine, others));

        assertEquals(1, service.getByOrder(5, customer).size());
    }

    @Test
    void getMyPayments_returnsCustomersPayments() {
        when(repository.findByCustomerIdOrderByCreatedAtDesc(1))
                .thenReturn(List.of(existing(PaymentStatus.PAID), existing(PaymentStatus.FAILED)));

        assertEquals(2, service.getMyPayments(customer).size());
    }
}

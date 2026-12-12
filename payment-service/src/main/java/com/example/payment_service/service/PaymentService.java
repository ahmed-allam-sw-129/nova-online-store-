package com.example.payment_service.service;

import com.example.payment_service.client.OrderClient;
import com.example.payment_service.dto.CreatePaymentRequest;
import com.example.payment_service.dto.OrderPaymentStatusRequest;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.entity.PaymentStatus;
import com.example.payment_service.exception.BusinessRuleException;
import com.example.payment_service.exception.ResourceNotFoundException;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository repository;
    private final PaymentGateway gateway;
    private final OrderClient orderClient;

    public PaymentService(PaymentRepository repository, PaymentGateway gateway, OrderClient orderClient) {
        this.repository = repository;
        this.gateway = gateway;
        this.orderClient = orderClient;
    }

    public PaymentResponse createPayment(CreatePaymentRequest req, AuthUser user) {
        if (repository.existsByOrderIdAndStatusIn(req.orderId(), List.of(PaymentStatus.PENDING, PaymentStatus.PAID))) {
            throw new BusinessRuleException("Order " + req.orderId() + " already has an active payment");
        }

        Payment payment = new Payment();
        payment.setOrderId(req.orderId());
        payment.setCustomerId(user.userId());
        payment.setAmount(req.amount());
        payment.setMethod(req.method());

        if (req.method() == PaymentMethod.CASH_ON_DELIVERY) {
            payment.setStatus(PaymentStatus.PENDING);
        } else {
            GatewayResult result = gateway.charge(req.amount(), req.method(), Boolean.TRUE.equals(req.simulateFailure()));
            payment.setStatus(result.success() ? PaymentStatus.PAID : PaymentStatus.FAILED);
            payment.setGatewayRef(result.reference());
        }

        Payment saved = repository.save(payment);
        notifyOrderService(saved);
        return PaymentResponse.from(saved);
    }

    public PaymentResponse getById(Integer id, AuthUser user) {
        Payment payment = findOrThrow(id);
        assertOwnerOrAdmin(payment, user);
        return PaymentResponse.from(payment);
    }

    public List<PaymentResponse> getByOrder(Integer orderId, AuthUser user) {
        List<PaymentResponse> result = repository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                .filter(p -> user.isAdmin() || p.getCustomerId().equals(user.userId()))
                .map(PaymentResponse::from)
                .toList();
        if (result.isEmpty()) {
            throw new ResourceNotFoundException("No payments found for order " + orderId);
        }
        return result;
    }

    public List<PaymentResponse> getMyPayments(AuthUser user) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(user.userId()).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    public PaymentResponse refund(Integer id) {
        Payment payment = findOrThrow(id);
        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new BusinessRuleException("Only PAID payments can be refunded (current status: "
                    + payment.getStatus() + ")");
        }
        payment.setStatus(PaymentStatus.REFUNDED);
        Payment saved = repository.save(payment);
        notifyOrderService(saved);
        return PaymentResponse.from(saved);
    }

    private Payment findOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + id + " not found"));
    }

    private void assertOwnerOrAdmin(Payment payment, AuthUser user) {
        if (!user.isAdmin() && !payment.getCustomerId().equals(user.userId())) {
            throw new AccessDeniedException("You can only view your own payments");
        }
    }

    private void notifyOrderService(Payment payment) {
        try {
            orderClient.updatePaymentStatus(payment.getOrderId(),
                    new OrderPaymentStatusRequest(payment.getPaymentId(), payment.getStatus().name()));
        } catch (Exception e) {
            log.warn("Could not notify order-service for order {}: {}", payment.getOrderId(), e.getMessage());
        }
    }
}

package com.example.payment_service.repository;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    List<Payment> findAllByOrderByCreatedAtDesc();

    List<Payment> findByOrderIdOrderByCreatedAtDesc(Integer orderId);

    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Integer customerId);

    boolean existsByOrderIdAndStatusIn(Integer orderId, Collection<PaymentStatus> statuses);
}

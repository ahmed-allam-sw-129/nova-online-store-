package com.example.payment_service.client;

import com.example.payment_service.dto.OrderPaymentStatusRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "${orders.service.name:orders-service}")
public interface OrderClient {

    @PutMapping("/api/orders/{orderId}/payment-status")
    void updatePaymentStatus(@PathVariable("orderId") Integer orderId,
                             @RequestBody OrderPaymentStatusRequest body);
}

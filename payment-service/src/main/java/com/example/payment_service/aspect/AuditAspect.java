package com.example.payment_service.aspect;

import com.example.payment_service.dto.PaymentResponse;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

    @AfterReturning(
            pointcut = "execution(* com.example.payment_service.service.PaymentService.createPayment(..))"
                    + " || execution(* com.example.payment_service.service.PaymentService.refund(..))",
            returning = "result")
    public void audit(JoinPoint jp, PaymentResponse result) {
        log.info("[AUDIT] user={} action={} paymentId={} status={} at={}",
                currentUser(), jp.getSignature().getName(), result.paymentId(), result.status(), LocalDateTime.now());
    }

    @AfterThrowing(
            pointcut = "execution(* com.example.payment_service.service.PaymentService.*(..))",
            throwing = "ex")
    public void logFailure(JoinPoint jp, Throwable ex) {
        log.warn("[FAILED] user={} method={} reason={}", currentUser(), jp.getSignature().getName(), ex.getMessage());
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "anonymous" : String.valueOf(auth.getPrincipal());
    }
}

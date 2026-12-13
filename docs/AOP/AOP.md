# AOP Aspects — Payment Service

| Aspect | Advice | Pointcut | Explanation |
|---|---|---|---|
| `ExecutionTimeAspect` | `@Around` | `execution(* com.example.payment_service.service.PaymentService.*(..))` | Matches any return type (`*`), any method name (`*`), and any parameters (`..`) on [`PaymentService`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java). Captures start time, executes `pjp.proceed()`, and logs elapsed milliseconds in `finally` (`[TIME] ... took X ms`). |
| `AuditAspect.audit` | `@AfterReturning` | `execution(* com.example.payment_service.service.PaymentService.createPayment(..)) \|\| execution(* com.example.payment_service.service.PaymentService.refund(..))` | Runs only after `createPayment` or `refund` returns successfully without throwing. Reads the authenticated `SecurityContext` principal and logs `[AUDIT] user=... action=... paymentId=... status=... at=...`. |
| `AuditAspect.logFailure` | `@AfterThrowing` | `execution(* com.example.payment_service.service.PaymentService.*(..))` | Runs whenever any method in [`PaymentService`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java) throws an exception (such as `BusinessRuleException` 409 or `ResourceNotFoundException` 404), logging `[FAILED] user=... method=... reason=...`. |

## How to Show AOP Output in the Discussion

Stream live AOP logs from `nova-payment-service` while running payment/refund requests:

```bash
docker logs -f nova-payment-service | grep -E "TIME|AUDIT|FAILED"
```

## Real Log Output (Captured from `nova-payment-service`)

```text
2026-12-13T08:24:03.086Z  INFO 1 --- [payment-service] [nio-8084-exec-9] c.e.p.aspect.ExecutionTimeAspect         : [TIME] PaymentService.createPayment(..) took 52 ms
2026-12-13T08:24:03.087Z  INFO 1 --- [payment-service] [nio-8084-exec-9] c.e.payment_service.aspect.AuditAspect   : [AUDIT] user=AuthUser[userId=1, role=CUSTOMER] action=createPayment paymentId=18 status=PAID at=2026-12-13T08:24:03.087105545
2026-12-13T08:24:03.335Z  INFO 1 --- [payment-service] [io-8084-exec-10] c.e.p.aspect.ExecutionTimeAspect         : [TIME] PaymentService.createPayment(..) took 23 ms
2026-12-13T08:24:03.335Z  INFO 1 --- [payment-service] [io-8084-exec-10] c.e.payment_service.aspect.AuditAspect   : [AUDIT] user=AuthUser[userId=1, role=CUSTOMER] action=createPayment paymentId=19 status=PAID at=2026-12-13T08:24:03.335734254
2026-12-13T08:24:03.374Z  INFO 1 --- [payment-service] [nio-8084-exec-1] c.e.p.aspect.ExecutionTimeAspect         : [TIME] PaymentService.getByOrder(..) took 3 ms
2026-12-13T08:24:03.425Z  INFO 1 --- [payment-service] [nio-8084-exec-2] c.e.p.aspect.ExecutionTimeAspect         : [TIME] PaymentService.refund(..) took 32 ms
2026-12-13T08:24:03.425Z  INFO 1 --- [payment-service] [nio-8084-exec-2] c.e.payment_service.aspect.AuditAspect   : [AUDIT] user=AuthUser[userId=1, role=ADMIN] action=refund paymentId=19 status=REFUNDED at=2026-12-13T08:24:03.425803879
2026-12-13T08:24:03.444Z  INFO 1 --- [payment-service] [nio-8084-exec-3] c.e.p.aspect.ExecutionTimeAspect         : [TIME] PaymentService.refund(..) took 3 ms
2026-12-13T08:24:03.444Z  WARN 1 --- [payment-service] [nio-8084-exec-3] c.e.payment_service.aspect.AuditAspect   : [FAILED] user=AuthUser[userId=1, role=ADMIN] method=refund reason=Only PAID payments can be refunded (current status: REFUNDED)
```

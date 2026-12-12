# AOP aspects - Payment Service

| Aspect | Advice | Pointcut | Explanation |
|--------|--------|----------|-------------|
| `ExecutionTimeAspect` | `@Around` | `execution(* com.example.payment_service.service.PaymentService.*(..))` | Any method (`*`), any args (`..`), of the class `PaymentService`. Starts a timer, calls `pjp.proceed()`, then logs the elapsed ms in `finally`. |
| `AuditAspect.audit` | `@AfterReturning` | `execution(*...PaymentService.createPayment(..)) \|\| execution(*...PaymentService.refund(..))` | Only runs when create or refund finished successfully; logs user, action, paymentId and status. |
| `AuditAspect.logFailure` | `@AfterThrowing` | `execution(* ...PaymentService.*(..))` | Runs when any service method throws (e.g. 409 business rule); logs the reason. |

Sample log output (paste the real one from your run in the report):

```
[TIME] PaymentService.createPayment(..) took 38 ms
[AUDIT] user=AuthUser[userId=1, role=CUSTOMER] action=createPayment paymentId=7 status=PAID at=2026-...
[FAILED] user=AuthUser[userId=99, role=ADMIN] method=refund reason=Only PAID payments can be refunded (current status: REFUNDED)
```

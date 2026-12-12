# OCL constraints - Payment Service

| # | Constraint | Enforced in |
|---|-----------|-------------|
| 1 | `context Payment inv positiveAmount: self.amount > 0` | `@DecimalMin(value="0.0", inclusive=false)` on `CreatePaymentRequest.amount`; DB `CHECK (amount >= 0)` as a second layer |
| 2 | `context Payment inv validOrderId: self.orderId > 0` | `@Positive` on `CreatePaymentRequest.orderId` |
| 3 | `context PaymentService::createPayment(req : CreatePaymentRequest)`<br>`pre noActivePayment: Payment.allInstances()->select(p \| p.orderId = req.orderId and (p.status = PaymentStatus::PENDING or p.status = PaymentStatus::PAID))->isEmpty()` | Check in `PaymentService.createPayment` (`existsByOrderIdAndStatusIn`) -> 409 |
| 4 | `context PaymentService::createPayment(req : CreatePaymentRequest) : PaymentResponse`<br>`post codIsPending: req.method = PaymentMethod::CASH_ON_DELIVERY implies result.status = PaymentStatus::PENDING` | Branch in `PaymentService.createPayment`; covered by `createPayment_cashOnDelivery_staysPending_andSkipsGateway` |
| 5 | `context PaymentService::refund(id : Integer)`<br>`pre onlyPaidCanBeRefunded: Payment.allInstances()->any(p \| p.paymentId = id).status = PaymentStatus::PAID` | Check in `PaymentService.refund` -> 409 |
| 6 | `context PaymentService::refund(id : Integer) : PaymentResponse`<br>`post refunded: result.status = PaymentStatus::REFUNDED` | `PaymentService.refund`; covered by `refund_paidPayment_becomesRefunded` |
| 7 | `context PaymentService::getById(id : Integer, user : AuthUser)`<br>`pre ownerOrAdmin: user.role = 'ADMIN' or Payment.allInstances()->any(p \| p.paymentId = id).customerId = user.userId` | `PaymentService.assertOwnerOrAdmin` -> 403 |
| 8 | `context Payment inv statusValues: Set{PENDING, PAID, FAILED, REFUNDED}->includes(self.status)` | Enum `PaymentStatus` + DB `CHECK (status IN (...))` |

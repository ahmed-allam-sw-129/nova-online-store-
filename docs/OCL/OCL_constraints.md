# OCL Constraints — Nova Online Store

Every OCL constraint below corresponds directly to the domain model and is enforced in the codebase via Bean Validation annotations, service-layer business rule checks, and/or SQL Server `CHECK` / `UNIQUE` constraints.

---

## 1. Admin Service (`admin-service`)

| # | OCL Constraint | Type | Enforced in | Result on Violation |
|---|---|---|---|---|
| 1 | `context Product inv nonNegativeStock: self.stockQuantity >= 0` | `inv` | `@Min(0)` on [`ProductRequest.stockQuantity`](../../admin-service/src/main/java/com/example/admin_service/dto/ProductRequest.java); `ProductService.adjustStock` check; DB `CHECK (stock_quantity >= 0)` in [`01_admin_service.sql`](../../database/01_admin_service.sql) | `400` on create/update, `409` on stock deduction |
| 2 | `context Product inv nonNegativePrice: self.price >= 0` | `inv` | `@DecimalMin(value = "0.0", inclusive = true)` on [`ProductRequest.price`](../../admin-service/src/main/java/com/example/admin_service/dto/ProductRequest.java); DB `CHECK (price >= 0)` in [`01_admin_service.sql`](../../database/01_admin_service.sql) | `400` Validation failed |
| 3 | `context Product inv oldPriceNotLower: self.oldPrice <> null implies self.oldPrice >= self.price` | `inv` | [`ProductService.validatePrices`](../../admin-service/src/main/java/com/example/admin_service/service/ProductService.java) | `400` Bad Request |
| 4 | `context ProductService::adjustStock(id : Integer, quantityChange : Integer)`<br>`pre activeWhenDeducting: quantityChange < 0 implies product.isActive = true` | `pre` | [`ProductService.adjustStock`](../../admin-service/src/main/java/com/example/admin_service/service/ProductService.java) | `409` Conflict |
| 5 | `context ProductService::adjustStock(id : Integer, quantityChange : Integer)`<br>`pre enoughStock: product.stockQuantity + quantityChange >= 0` | `pre` | [`ProductService.adjustStock`](../../admin-service/src/main/java/com/example/admin_service/service/ProductService.java) | `409` Conflict |
| 6 | `context ProductService::adjustStock(id : Integer, quantityChange : Integer) : ProductResponse`<br>`post stockUpdated: result.stockQuantity = product.stockQuantity@pre + quantityChange` | `post` | [`ProductService.adjustStock`](../../admin-service/src/main/java/com/example/admin_service/service/ProductService.java) | Updated `ProductResponse` persisted |
| 7 | `context Category inv uniqueName: Category.allInstances()->isUnique(c \| c.name.toLowerCase())` | `inv` | `existsByNameIgnoreCase` check in [`CategoryService.createCategory` / `updateCategory`](../../admin-service/src/main/java/com/example/admin_service/service/CategoryService.java); DB `UNIQUE` on `dbo.categories(name)` | `409` Conflict |
| 8 | `context CategoryService::deleteCategory(id : Integer)`<br>`pre noLinkedProducts: Product.allInstances()->select(p \| p.category.categoryId = id)->isEmpty()` | `pre` | `existsByCategory_CategoryId` check in [`CategoryService.deleteCategory`](../../admin-service/src/main/java/com/example/admin_service/service/CategoryService.java) | `409` Conflict |

---

## 2. Customers Service (`customers-service`)

| # | OCL Constraint | Type | Enforced in | Result on Violation |
|---|---|---|---|---|
| 9 | `context Customer inv uniqueEmail: Customer.allInstances()->isUnique(c \| c.email.toLowerCase())` | `inv` | `existsByEmail` / `existsByEmailAndIdNot` checks in [`CustomerService.register` / `update`](../../customers-service/src/main/java/com/example/customer_service/service/CustomerService.java); DB `UNIQUE` on `dbo.customers(email)` in [`02_customer_service.sql`](../../database/02_customer_service.sql) | `409` Conflict |
| 10 | `context Customer inv passwordLength: rawPassword.size() >= 8 and rawPassword.size() <= 72` | `inv` | `@Size(min = 8, max = 72)` on [`RegisterRequest.password`](../../customers-service/src/main/java/com/example/customer_service/dto/RegisterRequest.java) and [`ChangePasswordRequest.newPassword`](../../customers-service/src/main/java/com/example/customer_service/dto/ChangePasswordRequest.java) | `400` Validation failed |
| 11 | `context CustomerService::changePassword(id : Integer, req : ChangePasswordRequest)`<br>`pre currentPasswordCorrect: passwordEncoder.matches(req.currentPassword, customer.password)` | `pre` | [`CustomerService.changePassword`](../../customers-service/src/main/java/com/example/customer_service/service/CustomerService.java) | `400` Bad Request |
| 12 | `context CustomerService::changePassword(id : Integer, req : ChangePasswordRequest)`<br>`pre newDiffersFromCurrent: not passwordEncoder.matches(req.newPassword, customer.password)` | `pre` | [`CustomerService.changePassword`](../../customers-service/src/main/java/com/example/customer_service/service/CustomerService.java) | `400` Bad Request |
| 13 | `context CustomerService::login(req : LoginRequest)`<br>`pre activeCustomer: customer.active = true` | `pre` | `requireActive` in [`CustomerService.login`](../../customers-service/src/main/java/com/example/customer_service/service/CustomerService.java) | `403` Forbidden |

---

## 3. Orders Service (`orders-service`)

| # | OCL Constraint | Type | Enforced in | Result on Violation |
|---|---|---|---|---|
| 14 | `context OrderItem inv positiveQuantity: self.quantity >= 1` | `inv` | `@Min(1)` on [`OrderItemRequest.quantity`](../../orders-service/src/main/java/com/nova/orders_service/dto/OrderItemRequest.java); DB `CHECK (quantity >= 1)` in [`03_order_service.sql`](../../database/03_order_service.sql) | `400` Validation failed |
| 15 | `context Order inv hasItems: self.items->notEmpty()` | `inv` | `@NotEmpty` on [`CreateOrderRequest.items`](../../orders-service/src/main/java/com/nova/orders_service/dto/CreateOrderRequest.java) | `400` Validation failed |
| 16 | `context Order inv validStatus: Set{'pending', 'processing', 'shipped', 'delivered', 'cancelled'}->includes(self.status)` | `inv` | [`OrderStatus`](../../orders-service/src/main/java/com/nova/orders_service/entity/OrderStatus.java) enum + `@Pattern` on [`UpdateOrderStatusRequest.status`](../../orders-service/src/main/java/com/nova/orders_service/dto/UpdateOrderStatusRequest.java) + DB `CHECK (status IN (...))` | `400` Bad Request |
| 17 | `context OrderService::cancelOrder(orderId : Integer, requesterId : Integer, isAdmin : Boolean)`<br>`pre cancellable: Set{'pending', 'processing'}->includes(order.status)` | `pre` | [`OrderStatus.isCancellable()`](../../orders-service/src/main/java/com/nova/orders_service/entity/OrderStatus.java) in [`OrderService.cancelOrder`](../../orders-service/src/main/java/com/nova/orders_service/service/OrderService.java) | `409` Conflict |
| 18 | `context OrderService::cancelOrder(orderId : Integer, requesterId : Integer, isAdmin : Boolean)`<br>`pre ownerOrAdmin: isAdmin or order.customerId = requesterId` | `pre` | Ownership check in [`OrderService.cancelOrder`](../../orders-service/src/main/java/com/nova/orders_service/service/OrderService.java) | `403` Forbidden |
| 19 | `context OrderService::cancelOrder(orderId : Integer, requesterId : Integer, isAdmin : Boolean) : OrderResponse`<br>`post cancelled: result.status = 'cancelled'` | `post` | [`OrderService.cancelOrder`](../../orders-service/src/main/java/com/nova/orders_service/service/OrderService.java) (also restores stock) | `OrderResponse` with `status = "cancelled"` |
| 20 | `context OrderService::updateOrderStatus(orderId : Integer, adminId : Integer, rawStatus : String)`<br>`pre notFinal: order.status <> 'cancelled' and order.status <> 'delivered'` | `pre` | Final-state guards in [`OrderService.updateOrderStatus`](../../orders-service/src/main/java/com/nova/orders_service/service/OrderService.java) | `409` Conflict |

---

## 4. Payment Service (`payment-service`)

| # | OCL Constraint | Type | Enforced in | Result on Violation |
|---|---|---|---|---|
| 21 | `context Payment inv positiveAmount: self.amount > 0` | `inv` | `@DecimalMin(value = "0.0", inclusive = false)` on [`CreatePaymentRequest.amount`](../../payment-service/src/main/java/com/example/payment_service/dto/CreatePaymentRequest.java); DB `CHECK (amount >= 0)` in [`04_payment_service.sql`](../../database/04_payment_service.sql) | `400` Validation failed |
| 22 | `context Payment inv validOrderId: self.orderId > 0` | `inv` | `@Positive` on [`CreatePaymentRequest.orderId`](../../payment-service/src/main/java/com/example/payment_service/dto/CreatePaymentRequest.java) | `400` Validation failed |
| 23 | `context PaymentService::createPayment(req : CreatePaymentRequest, user : AuthUser)`<br>`pre noActivePayment: Payment.allInstances()->select(p \| p.orderId = req.orderId and (p.status = PaymentStatus::PENDING or p.status = PaymentStatus::PAID))->isEmpty()` | `pre` | `existsByOrderIdAndStatusIn` check in [`PaymentService.createPayment`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java) | `409` Conflict |
| 24 | `context PaymentService::createPayment(req : CreatePaymentRequest, user : AuthUser) : PaymentResponse`<br>`post codIsPending: req.method = PaymentMethod::CASH_ON_DELIVERY implies result.status = PaymentStatus::PENDING` | `post` | [`CashOnDeliveryPaymentStrategy.process`](../../payment-service/src/main/java/com/example/payment_service/strategy/CashOnDeliveryPaymentStrategy.java) (dispatched by [`PaymentStrategyFactory`](../../payment-service/src/main/java/com/example/payment_service/strategy/PaymentStrategyFactory.java) in `PaymentService.createPayment`); covered by [`PaymentServiceTest`](../../payment-service/src/test/java/com/example/payment_service/service/PaymentServiceTest.java) | `PaymentResponse` with `status = PENDING` |
| 25 | `context PaymentService::refund(id : Integer)`<br>`pre onlyPaidCanBeRefunded: Payment.allInstances()->any(p \| p.paymentId = id).status = PaymentStatus::PAID` | `pre` | Status check in [`PaymentService.refund`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java) | `409` Conflict |
| 26 | `context PaymentService::refund(id : Integer) : PaymentResponse`<br>`post refunded: result.status = PaymentStatus::REFUNDED` | `post` | [`PaymentService.refund`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java) (notifies `orders-service` via OpenFeign) | `PaymentResponse` with `status = REFUNDED` |
| 27 | `context PaymentService::getById(id : Integer, user : AuthUser)`<br>`pre ownerOrAdmin: user.role = 'ADMIN' or Payment.allInstances()->any(p \| p.paymentId = id).customerId = user.userId` | `pre` | `assertOwnerOrAdmin` in [`PaymentService.getById`](../../payment-service/src/main/java/com/example/payment_service/service/PaymentService.java) | `403` Forbidden |
| 28 | `context Payment inv statusValues: Set{PENDING, PAID, FAILED, REFUNDED}->includes(self.status)` | `inv` | [`PaymentStatus`](../../payment-service/src/main/java/com/example/payment_service/entity/PaymentStatus.java) enum + DB `CHECK (status IN (...))` | `400` / DB constraint |

> **Note for Reviewers / Team Contributions:**  
> This `master` branch contains the final integrated microservices platform. To inspect individual team members' work, standalone modules, or development history, please switch between the repository branches:
> ```bash
> git fetch --all
> git branch -r                  # List all remote branches
> git checkout <branch-name>     # Switch to a specific member's branch
> ```

# Nova Online Store

Microservices e-commerce platform built with Spring Boot, Spring Cloud (Eureka + API Gateway), SQL Server, Docker Compose, and two vanilla HTML/CSS/JS frontends.

## Team Members & Contributions

| Team Member | Assigned Modules & Responsibilities |
|---|---|
| **Ahmed Hany** | Admin Service (`admin-service`), Eureka Server (`eureka-server`) |
| **Mark Basem** | Payment Service (`payment-service`), API Gateway (`api-gateway`) |
| **Shenouda Atef** | Orders Service (`orders-service`), Docker Compose (`docker-compose.yml`) |
| **Yahia Abdelrahman** | Customers Service (`customers-service`), Swagger Documentation, Eureka Server (`eureka-server`) |
| **Abdallah Amr** | Admin Dashboard Frontend (`frontend/admin-dashboard`), Swagger Documentation, Postman Collection (Admin APIs) |
| **Yassin Mohamed** | Customer Storefront Frontend (`frontend/customer-store`) |

## Project Structure

```text
nova-online-store--customer-service/
├── docker-compose.yml          # Full stack: SQL Server, db-init, Eureka, Gateway, 4 services, 2 frontends
├── database/                   # Idempotent SQL Server init scripts (01..04 + init.sh)
├── eureka-server/              # Spring Cloud Netflix Eureka registry (8761)
├── api-gateway/                # Spring Cloud Gateway + JWT filter (8080)
├── admin-service/              # Catalog (categories, products, stock) & admin auth (8085)
├── customers-service/          # Customer registration, login, profile & admin management (8081)
├── orders-service/             # Orders, stock reservation & cancellation saga (8083)
├── payment-service/            # Payments, refunds (OpenFeign -> orders-service) & Spring AOP (8084)
├── frontend/
│   ├── customer-store/         # Storefront UI (3000)
│   └── admin-dashboard/        # Admin Dashboard UI (5173)
└── docs/                       # SRS, diagrams, OCL, Postman, final-report
```

## Ports & Links

| Service / App | Port | URL / Link |
|---|---|---|
| API Gateway (Single Entry Point) | `8080` | `http://localhost:8080` |
| Eureka Dashboard | `8761` | http://localhost:8761 |
| Customer Storefront | `3000` | http://localhost:3000 |
| Admin Dashboard | `5173` | http://localhost:5173 |
| Admin Service & Swagger UI | `8085` | http://localhost:8085/swagger-ui.html |
| Customers Service & Swagger UI | `8081` | http://localhost:8081/swagger-ui.html |
| Orders Service & Swagger UI | `8083` | http://localhost:8083/swagger-ui.html |
| Payment Service & Swagger UI | `8084` | http://localhost:8084/swagger-ui.html |
| SQL Server | `1433` | `localhost:1433` (`nova_admin_db`, `nova_customer_db`, `nova_order_db`, `nova_payment_db`) |

## Run with Docker Compose

```bash
docker compose up --build -d
```

1. `sqlserver` starts on port `1433` and `db-init` initializes all 4 databases (`nova_admin_db`, `nova_customer_db`, `nova_order_db`, `nova_payment_db`) with default seed data.
2. `eureka-server` starts on port `8761`, then all 4 business services and `api-gateway` register automatically (`ADMIN-SERVICE`, `CUSTOMERS-SERVICE`, `ORDERS-SERVICE`, `PAYMENT-SERVICE`, `API-GATEWAY`).
3. Both frontends (`http://localhost:3000` and `http://localhost:5173`) send all requests through the API Gateway (`http://localhost:8080`).

To stop the stack:

```bash
docker compose down
```

## Default Seed Accounts

| Role | Email | Password | Login Endpoint (via Gateway) |
|---|---|---|---|
| `ADMIN` | `admin@nova.store` | `Admin@12345` | `POST http://localhost:8080/api/admin/auth/login` |
| `CUSTOMER` | `sara@nova.store` | `Admin@12345` | `POST http://localhost:8080/api/customers/login` |

## Cross-Service Flows

- **Checkout (`POST /api/orders`)**: `orders-service` validates the caller JWT itself (`JwtHeaderFilter`), fetches product details from `admin-service`, deducts stock using a short-lived `SERVICE` token (`ServiceTokenProvider`) so customers can no longer alter stock directly, persists the order, and processes payment via `payment-service` (`PAYMENT-SERVICE`). Card/wallet payments move the order to `processing`; cash-on-delivery keeps it `pending`; failed payments cancel the order and restore stock.
- **Refund (`PUT /api/payments/{id}/refund`)**: `payment-service` marks a `PAID` payment as `REFUNDED` and notifies `orders-service` via OpenFeign (`PUT /api/orders/{id}/payment-status`), which cancels the order and restores product stock in `admin-service`.
- **Spring AOP (`payment-service`)**: `ExecutionTimeAspect` (`@Around`) logs execution time for every `PaymentService` method, and `AuditAspect` (`@AfterReturning`, `@AfterThrowing`) logs payment/refund audit records and business-rule failures.
- **Design Patterns (`payment-service`)**: `PaymentStrategy` + `AbstractGatewayPaymentStrategy` (`CardPaymentStrategy`, `WalletPaymentStrategy`, `CashOnDeliveryPaymentStrategy`) + `PaymentStrategyFactory` (Strategy + Factory patterns).

## Postman Collection

Import both files from `docs/Postman/` into Postman:
- Collection: `docs/Postman/Nova_Online_Store.postman_collection.json` (66 requests across Eureka, Admin Service, Customers Service, Orders Service, Payment Service, and Cleanup — all routed through `{{baseUrl}}` = `http://localhost:8080`)
- Environment: `docs/Postman/Nova_Local.postman_environment.json`

Select **Nova Online Store - Local** and run the collection in folder order (`1 - Eureka` through `6 - Cleanup`); tokens (`adminToken`, `customerToken`) and created IDs are saved automatically between requests.

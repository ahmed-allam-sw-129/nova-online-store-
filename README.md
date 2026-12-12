# Nova Store — integrated project

| Part | Folder | Port |
|---|---|---|
| Eureka server | `eureka-server` | 8761 |
| API gateway (JWT check, routes `/api/orders/**`, `/api/payments/**`) | `api-gateway` | 8080 |
| customer-service (not included, issues the JWT) | — | 8081 |
| orders-service | `orders-service` | 8083 |
| payment-service | `payment-service` | 8084 |
| Storefront | `Negro-online-store--admin_FrontEnd/frontend/customer-store` | 3000 |
| Admin dashboard | `Negro-online-store--admin_FrontEnd/frontend/admin-dashboard` | 5173 |

## Databases (SQL Server)
- `nova_order_db` — orders-service scripts
- `nova_payment_db` — run `payment-service/database/04_payment_service.sql` (resets it)

## Run order
1. `eureka-server` (8761)
2. `orders-service` with Spring profile **integrated** (IntelliJ: Active profiles = `integrated`, or env `SPRING_PROFILES_ACTIVE=integrated`). This turns on Eureka and the real payment client. Without the profile it still runs standalone with the mock payment client.
3. `payment-service` (8084)
4. `api-gateway` (8080). Without Eureka use profile `direct` (routes straight to localhost:8083/8084).
5. Frontends: serve `customer-store` on 3000 and `admin-dashboard` on 5173 (e.g. `npx serve -l 3000 .`).

## Flow
Browser -> gateway (validates JWT, sets `X-User-Id` / `X-User-Role`) -> orders-service -> (Authorization forwarded) -> payment-service.
- card / wallet -> payment PAID -> order `processing`
- cash_on_delivery -> payment PENDING -> order stays `pending`
- payment failed -> order cancelled, stock restored
- Admin refund (`PUT /api/payments/{id}/refund`) -> payment-service calls orders-service `PUT /api/orders/{id}/payment-status` -> order cancelled, stock restored.

## JWT
The gateway and payment-service use the same HS256 secret (`jwt.secret`, env `JWT_SECRET`, default `nova-super-secret-key-change-me-at-least-32-chars`) and read claims `userId` (or numeric `sub`) and `role` (ADMIN / CUSTOMER). The token must come from customer-service login, so its secret and claims must match.

## Tests
`mvn test` inside `orders-service`, `payment-service`, `api-gateway`.

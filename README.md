# NovaStore

    NovaStore/
    ├── frontend/
    │   ├── customer-store/       storefront (HTML/CSS/vanilla JS)   -> http://localhost:3000
    │   └── admin-dashboard/      admin (HTML/CSS/vanilla JS)        -> http://localhost:5173
    ├── backend/
    │   ├── pom.xml               aggregator: open this one in IntelliJ, it loads both services
    │   ├── admin-service/        ADMIN service    (Spring Boot, JPA, JWT)  -> http://localhost:8080/api
    │   ├── customers-service/    CUSTOMER service (Spring Boot, JPA, JWT)  -> http://localhost:8081/api/customers
    │   └── orders / payments / products services   (not built yet)
    ├── infrastructure/           eureka-server, api-gateway, docker-compose.yml (not built yet)
    └── docs/                     SRS, diagrams, OCL, Postman, final-report

## Ports

| Part | Port |
|---|---|
| admin-service (`AdminServiceApplication`) | 8080 |
| customers-service (`CustomerServiceApplication`) | 8081 |
| Storefront | 3000 |
| Admin dashboard | 5173 |
| SQL Server | 1433 |

## Requirements

- JDK 25 (or change `java.version` in both poms; 17+ works with Spring Boot 4)
- SQL Server with the `Nova_store` database
- Node.js (only for `npx serve`)

## Database settings (one place for both services)

Both services read the same environment variables, with the same defaults:

| Variable | Default |
|---|---|
| `NOVA_DB_URL` | `jdbc:sqlserver://localhost:1433;databaseName=Nova_store;encrypt=true;trustServerCertificate=true` |
| `NOVA_DB_USER` | `sa` |
| `NOVA_DB_PASS` | `Nova@12345` |
| `NOVA_JWT_SECRET` | dev secret, **must be the same in both services** |

## Run

1. IntelliJ: open the project folder, then load `backend/pom.xml` as a Maven project.
2. Run `AdminServiceApplication` (admin-service) and `CustomerServiceApplication` (customers-service).
3. Frontends:

        cd frontend/customer-store && npx serve . -l 3000
        cd frontend/admin-dashboard && npx serve . -l 5173

The storefront footer links to the admin, and the admin's "Back to storefront" links back.

## How the two services work together

- Same database and same `CUSTOMERS` table: a customer who signs up in the storefront (8081) shows up in the admin dashboard (8080).
- Both are Spring Boot services with the same layers (Controller -> Service -> Repository), DTOs, `@Valid`,
  the same `@RestControllerAdvice` error format `{"status", "message", "errors"}` and the same JWT secret.
- Roles: `ADMIN` token from `POST 8080/api/auth/login`, `CUSTOMER` token from `POST 8081/api/customers/login`.
  An ADMIN token is also accepted by customers-service (e.g. `GET /api/customers`, `DELETE /api/customers/{id}`).
- admin-service: `GET /api/products` and `GET /api/categories` are public, every other `/api/**` call needs role `ADMIN`.
- Passwords: customers are stored as BCrypt. Old seed rows (plain / `hashCode` hash) can still log in and customers
  are re-saved as BCrypt on first login. Admin rows are accepted in the old formats too (not rewritten).

## admin-service endpoints (same URLs the dashboard already used)

| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/login` | returns `{id, name, initials, email, token, tokenType}` |
| GET / POST | `/api/categories` | 201 on create |
| PUT / DELETE | `/api/categories/{id}` | 204 on delete, 409 if it still has products |
| GET / POST | `/api/products` | category must exist, stock >= 0, badge in Best seller / Sale / New |
| PUT / DELETE | `/api/products/{id}` | 409 if the product appears in orders |
| GET / POST | `/api/customers` | POST = admin creates a customer (also `/register`) |
| GET / POST | `/api/orders` | 409 if the product is inactive or stock is not enough |
| POST | `/api/orders/{id}/cancel` | 409 if shipped or delivered, stock goes back |
| GET / POST | `/api/payments` | 409 if the order is cancelled or already paid |
| GET | `/api/admin/extras` | Created_at dates for the dashboard |

## Eureka, Swagger and Postman

| Part | URL |
|---|---|
| Eureka dashboard (`EurekaServerApplication`, infrastructure/eureka-server) | http://localhost:8761 |
| admin-service Swagger UI | http://localhost:8080/swagger-ui.html |
| customers-service Swagger UI | http://localhost:8081/swagger-ui.html |
| OpenAPI JSON (admin / customers) | http://localhost:8080/v3/api-docs , http://localhost:8081/v3/api-docs |

**Start order:** SQL Server -> `EurekaServerApplication` -> `AdminServiceApplication` -> `CustomerServiceApplication`.
Both services register in Eureka as `ADMIN-SERVICE` and `CUSTOMERS-SERVICE`. Set `EUREKA_URL` to point somewhere else.

**Swagger:** log in through the login endpoint, copy the `token`, click **Authorize** and paste it (no `Bearer ` prefix).

**Postman:** import `docs/Postman/Nova.postman_collection.json` and `docs/Postman/Nova.postman_environment.json`,
select the **Nova - Local** environment and run the collection (folders are numbered in run order).

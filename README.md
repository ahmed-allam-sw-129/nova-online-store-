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

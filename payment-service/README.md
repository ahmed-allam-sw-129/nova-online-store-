# Payment Service

Port **8084** · Eureka name `payment-service` · DB `nova_payment_db` (SQL Server)

| Method | Endpoint | Role | Success | Errors |
|--------|----------|------|---------|--------|
| POST | `/api/payments` | CUSTOMER | 201 | 400, 401, 403, 409 |
| GET | `/api/payments/{id}` | CUSTOMER (own) / ADMIN | 200 | 401, 403, 404 |
| GET | `/api/payments/order/{orderId}` | CUSTOMER (own) / ADMIN | 200 | 401, 404 |
| GET | `/api/payments/my-payments` | CUSTOMER | 200 | 401, 403 |
| PUT | `/api/payments/{id}/refund` | ADMIN | 200 | 401, 403, 404, 409 |

Swagger: http://localhost:8084/swagger-ui.html · Eureka: http://localhost:8761

## Run from VS Code
1. Install **Extension Pack for Java** + **Spring Boot Extension Pack**.
2. Run `database/04_payment_service.sql` in SSMS / Azure Data Studio (TCP/IP enabled on 1433).
3. Edit `src/main/resources/application.properties` (DB user/password, `jwt.secret`) or set env vars `DB_URL DB_USER DB_PASSWORD JWT_SECRET EUREKA_URL`.
4. Start Eureka (8761) first, then the service: Spring Boot Dashboard -> payment-service -> Run, or `mvn spring-boot:run`.

## Tests
`mvn test` (or the Testing beaker icon in VS Code). Unit tests (Mockito) for the service and `@WebMvcTest` for the controller + security; no DB or Eureka needed.

## Docker
```
docker build -t payment-service .
docker run -p 8084:8084 -e DB_URL="jdbc:sqlserver://host.docker.internal:1433;databaseName=nova_payment_db;encrypt=true;trustServerCertificate=true" -e DB_USER=sa -e DB_PASSWORD=... -e EUREKA_URL=http://host.docker.internal:8761/eureka payment-service
```

# Orders Service (orders-service)

Spring Boot microservice for managing orders and order items in Nova Store.

## Default Configuration
- Port: 8083 (configurable via SERVER_PORT)
- Database: SQL Server (nova_order_db)
- Postman Collection: orders-service.postman_collection.json

## Setup & Run

### 1. Create the Database
Run nova_order_db.sql in SQL Server (SSMS or sqlcmd).
If using sqlcmd, include -I so QUOTED_IDENTIFIER is enabled for the persisted computed columns (shipping_fee, total):

    sqlcmd -S localhost,1433 -U sa -P "NovaStore@123" -I -C -i nova_order_db.sql

### 2. Configure Credentials (if needed)
Update src/main/resources/application.properties or pass environment variables (DB_URL, DB_USERNAME, DB_PASSWORD, SERVER_PORT).

### 3. Start the Service

    ./mvnw spring-boot:run

## Required Request Headers
- Customer requests: X-User-Id: <customerId>, X-User-Role: customer
- Admin requests: X-User-Id: <adminId>, X-User-Role: admin

## Endpoints
- POST /api/orders — Create a new order
- GET /api/orders — List all orders (admin) or customer's orders (customer)
- GET /api/orders/{id} — Get order details by ID
- PUT /api/orders/{id}/status — Update order status (admin)
- PUT /api/orders/{id}/cancel — Cancel order

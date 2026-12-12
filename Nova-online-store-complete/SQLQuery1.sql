/* Run against nova_admin_db (after 01_admin_service.sql). Safe to run twice. */
USE nova_admin_db;
GO

IF OBJECT_ID('dbo.orders', 'U') IS NULL
CREATE TABLE dbo.orders (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    order_reference VARCHAR(30)   NOT NULL UNIQUE,
    customer_id     INT           NULL,
    product_name    VARCHAR(150)  NULL,
    quantity        INT           NOT NULL DEFAULT 1,
    total           DECIMAL(10,2) NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'pending',
    payment_status  VARCHAR(20)   NOT NULL DEFAULT 'pending',
    created_at      DATETIME2     NOT NULL DEFAULT SYSDATETIME()
);
GO

IF OBJECT_ID('dbo.payments', 'U') IS NULL
CREATE TABLE dbo.payments (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    order_id   INT           NOT NULL REFERENCES dbo.orders(id),
    amount     DECIMAL(10,2) NOT NULL,
    method     VARCHAR(30)   NOT NULL DEFAULT 'card',
    status     VARCHAR(20)   NOT NULL DEFAULT 'pending',
    created_at DATETIME2     NOT NULL DEFAULT SYSDATETIME()
);
GO

/* Admin account:  admin@nova.store  /  Admin@12345 */
IF NOT EXISTS (SELECT 1 FROM dbo.admins WHERE email = 'admin@nova.store')
INSERT INTO dbo.admins (name, email, password_hash, is_active, created_at)
VALUES ('Nova Admin', 'admin@nova.store',
        '$2a$10$btBe9zKFl8Ms4xH.F9hu1epBNPTYn5SlwHWt7E6DK0BhB2MX6ROuu', 1, SYSDATETIME());
GO

/* Optional demo rows */
IF NOT EXISTS (SELECT 1 FROM dbo.orders)
BEGIN
    INSERT INTO dbo.orders (order_reference, customer_id, product_name, quantity, total, status, payment_status, created_at) VALUES
    ('ORD-1001', 1, 'Studio Wireless Headphones', 1, 129.00, 'delivered',  'paid',    DATEADD(DAY, -5, SYSDATETIME())),
    ('ORD-1002', 1, 'Everyday Smart Watch',       2, 178.00, 'shipped',    'paid',    DATEADD(DAY, -3, SYSDATETIME())),
    ('ORD-1003', 1, 'Ceramic Everyday Mug',       3,  72.00, 'pending',    'pending', DATEADD(DAY, -1, SYSDATETIME()));

    INSERT INTO dbo.payments (order_id, amount, method, status, created_at)
    SELECT id, total, 'card', payment_status, created_at FROM dbo.orders;
END
GO
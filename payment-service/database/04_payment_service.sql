USE master;
GO

IF DB_ID('nova_payment_db') IS NOT NULL
BEGIN
    ALTER DATABASE nova_payment_db SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE nova_payment_db;
END
GO

CREATE DATABASE nova_payment_db;
GO

USE nova_payment_db;
GO

CREATE TABLE payments (
    payment_id  INT IDENTITY(1,1) PRIMARY KEY,
    order_id    INT           NOT NULL,
    customer_id INT           NOT NULL,
    amount      DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    method      VARCHAR(20)   NOT NULL
                CHECK (method IN ('card', 'cash_on_delivery', 'wallet')),
    status      VARCHAR(20)   NOT NULL DEFAULT 'pending'
                CHECK (status IN ('pending', 'paid', 'failed', 'refunded')),
    gateway_ref VARCHAR(100)  NULL,
    created_at  DATETIME      NOT NULL DEFAULT GETDATE()
);
GO

CREATE INDEX ix_payments_order    ON payments(order_id);
CREATE INDEX ix_payments_customer ON payments(customer_id);
CREATE INDEX ix_payments_status   ON payments(status);
GO

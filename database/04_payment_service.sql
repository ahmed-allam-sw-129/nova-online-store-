SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

USE master;
GO

IF DB_ID('nova_payment_db') IS NULL
BEGIN
    CREATE DATABASE nova_payment_db;
END
GO

USE nova_payment_db;
GO

IF OBJECT_ID('dbo.payments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.payments (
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
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_payments_order' AND object_id = OBJECT_ID('dbo.payments'))
    CREATE INDEX ix_payments_order ON dbo.payments(order_id);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_payments_customer' AND object_id = OBJECT_ID('dbo.payments'))
    CREATE INDEX ix_payments_customer ON dbo.payments(customer_id);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_payments_status' AND object_id = OBJECT_ID('dbo.payments'))
    CREATE INDEX ix_payments_status ON dbo.payments(status);
GO

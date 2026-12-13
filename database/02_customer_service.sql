SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

USE master;
GO

IF DB_ID('nova_customer_db') IS NULL
BEGIN
    CREATE DATABASE nova_customer_db;
END
GO

USE nova_customer_db;
GO

IF OBJECT_ID('dbo.customers', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.customers (
        customer_id   INT IDENTITY(1,1) PRIMARY KEY,
        name          VARCHAR(100) NOT NULL,
        email         VARCHAR(150) NOT NULL UNIQUE,
        phone         VARCHAR(30)  NULL,
        password_hash VARCHAR(255) NOT NULL,
        is_active     BIT          NOT NULL DEFAULT 1,
        created_at    DATETIME2    NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.customers WHERE email = 'sara@nova.store')
BEGIN
    INSERT INTO dbo.customers (name, email, phone, password_hash, is_active, created_at)
    VALUES ('Sara Ahmed', 'sara@nova.store', '+201001234567',
            '$2a$10$btBe9zKFl8Ms4xH.F9hu1epBNPTYn5SlwHWt7E6DK0BhB2MX6ROuu', 1, SYSDATETIME());
END
GO

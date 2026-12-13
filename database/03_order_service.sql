SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

USE master;
GO

IF DB_ID('nova_order_db') IS NULL
BEGIN
    CREATE DATABASE nova_order_db;
END
GO

USE nova_order_db;
GO

IF OBJECT_ID('dbo.orders', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders (
        order_id        INT IDENTITY(1,1) PRIMARY KEY,
        order_reference VARCHAR(20) NOT NULL UNIQUE,
        customer_id     INT NOT NULL,
        address_id      INT NOT NULL,
        subtotal        DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
        shipping_fee    AS (CAST(CASE WHEN subtotal >= 75 THEN 0 ELSE 5 END AS DECIMAL(10,2))) PERSISTED,
        total           AS (CAST(subtotal + CASE WHEN subtotal >= 75 THEN 0 ELSE 5 END AS DECIMAL(10,2))) PERSISTED,
        status          VARCHAR(20) NOT NULL DEFAULT 'pending'
                        CHECK (status IN ('pending', 'processing', 'shipped', 'delivered', 'cancelled')),
        updated_by      INT NULL,
        created_at      DATETIME NOT NULL DEFAULT GETDATE()
    );
END
GO

IF OBJECT_ID('dbo.order_items', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_items (
        order_item_id   INT IDENTITY(1,1) PRIMARY KEY,
        order_id        INT NOT NULL,
        product_id      INT NOT NULL,
        product_name    VARCHAR(150) NOT NULL,
        unit_price      DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
        quantity        INT NOT NULL DEFAULT 1 CHECK (quantity >= 1),
        CONSTRAINT fk_order_items_orders
            FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE
    );
END
GO

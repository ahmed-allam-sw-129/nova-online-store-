SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

USE master;
GO

IF DB_ID('nova_admin_db') IS NULL
BEGIN
    CREATE DATABASE nova_admin_db;
END
GO

USE nova_admin_db;
GO

IF OBJECT_ID('dbo.admins', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.admins (
        admin_id      INT IDENTITY(1,1) PRIMARY KEY,
        name          VARCHAR(100) NOT NULL,
        email         VARCHAR(150) NOT NULL UNIQUE,
        password_hash VARCHAR(255) NOT NULL,
        is_active     BIT          NOT NULL DEFAULT 1,
        created_at    DATETIME2    NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF OBJECT_ID('dbo.categories', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.categories (
        category_id INT IDENTITY(1,1) PRIMARY KEY,
        name        VARCHAR(80)  NOT NULL UNIQUE,
        image_url   VARCHAR(255) NULL,
        created_by  INT          NULL CONSTRAINT fk_categories_admins REFERENCES dbo.admins(admin_id),
        created_at  DATETIME2    NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF OBJECT_ID('dbo.products', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.products (
        product_id     INT IDENTITY(1,1) PRIMARY KEY,
        category_id    INT           NOT NULL CONSTRAINT fk_products_categories REFERENCES dbo.categories(category_id),
        name           VARCHAR(150)  NOT NULL,
        description    VARCHAR(MAX)  NULL,
        price          DECIMAL(10,2) NOT NULL CHECK (price >= 0),
        old_price      DECIMAL(10,2) NULL CHECK (old_price >= 0),
        image_url      VARCHAR(255)  NOT NULL,
        badge          VARCHAR(20)   NULL CHECK (badge IS NULL OR badge IN ('Best seller', 'Sale', 'New')),
        stock_quantity INT           NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
        is_active      BIT           NOT NULL DEFAULT 1,
        created_by     INT           NULL CONSTRAINT fk_products_admins REFERENCES dbo.admins(admin_id),
        created_at     DATETIME2     NOT NULL DEFAULT SYSDATETIME()
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.admins WHERE email = 'admin@nova.store')
BEGIN
    INSERT INTO dbo.admins (name, email, password_hash, is_active, created_at)
    VALUES ('Nova Admin', 'admin@nova.store',
            '$2a$10$btBe9zKFl8Ms4xH.F9hu1epBNPTYn5SlwHWt7E6DK0BhB2MX6ROuu', 1, SYSDATETIME());
END
GO

DECLARE @AdminId INT = (SELECT TOP 1 admin_id FROM dbo.admins WHERE email = 'admin@nova.store');

IF NOT EXISTS (SELECT 1 FROM dbo.categories WHERE name = 'Electronics')
    INSERT INTO dbo.categories (name, image_url, created_by) VALUES ('Electronics', 'src/assets/images/headphones.jpg', @AdminId);
IF NOT EXISTS (SELECT 1 FROM dbo.categories WHERE name = 'Accessories')
    INSERT INTO dbo.categories (name, image_url, created_by) VALUES ('Accessories', 'src/assets/images/backpack.jpg', @AdminId);
IF NOT EXISTS (SELECT 1 FROM dbo.categories WHERE name = 'Home & Living')
    INSERT INTO dbo.categories (name, image_url, created_by) VALUES ('Home & Living', 'src/assets/images/mug.jpg', @AdminId);
IF NOT EXISTS (SELECT 1 FROM dbo.categories WHERE name = 'Lifestyle')
    INSERT INTO dbo.categories (name, image_url, created_by) VALUES ('Lifestyle', 'src/assets/images/sneakers.jpg', @AdminId);
GO

IF NOT EXISTS (SELECT 1 FROM dbo.products)
BEGIN
    DECLARE @AdminId INT = (SELECT TOP 1 admin_id FROM dbo.admins WHERE email = 'admin@nova.store');
    DECLARE @CatElec INT = (SELECT category_id FROM dbo.categories WHERE name = 'Electronics');
    DECLARE @CatAcc  INT = (SELECT category_id FROM dbo.categories WHERE name = 'Accessories');
    DECLARE @CatHome INT = (SELECT category_id FROM dbo.categories WHERE name = 'Home & Living');
    DECLARE @CatLife INT = (SELECT category_id FROM dbo.categories WHERE name = 'Lifestyle');

    INSERT INTO dbo.products (category_id, name, description, price, old_price, image_url, badge, stock_quantity, is_active, created_by)
    VALUES
    (@CatElec, 'Studio Wireless Headphones', 'Over-ear wireless headphones with rich, balanced sound, soft cushions and all-day battery life.', 129.00, 159.00, 'src/assets/images/headphones.jpg', 'Best seller', 25, 1, @AdminId),
    (@CatElec, 'Everyday Smart Watch', 'A light, minimal smart watch with a soft silicone strap. Tracks steps, sleep and notifications.', 89.00, 119.00, 'src/assets/images/watch.jpg', 'Sale', 18, 1, @AdminId),
    (@CatAcc,  'Minimal Everyday Backpack', 'A clean, water-resistant backpack with a padded laptop sleeve and room for your whole day.', 59.00, NULL, 'src/assets/images/backpack.jpg', NULL, 30, 1, @AdminId),
    (@CatElec, 'Portable Bluetooth Speaker', 'Splash-proof speaker with punchy sound that goes from the desk to the park.', 49.00, 69.00, 'src/assets/images/speaker.jpg', 'Sale', 15, 1, @AdminId),
    (@CatAcc,  'Classic Leather Sunglasses', 'Round-frame sunglasses with a slim metal frame and UV-protective green lenses.', 39.00, NULL, 'src/assets/images/sunglasses.jpg', 'New', 40, 1, @AdminId),
    (@CatHome, 'Ceramic Everyday Mug', 'A hand-finished ceramic mug with a comfortable handle. Dishwasher and microwave safe.', 24.00, NULL, 'src/assets/images/mug.jpg', NULL, 12, 1, @AdminId),
    (@CatElec, 'Wireless Desk Mouse', 'A lightweight wireless mouse with a quiet click, precise tracking and long battery life.', 35.00, NULL, 'src/assets/images/mouse.jpg', NULL, 20, 1, @AdminId),
    (@CatLife, 'Essential Canvas Sneakers', 'Sturdy canvas sneakers with a cushioned sole. Currently out of stock — check back soon.', 65.00, NULL, 'src/assets/images/sneakers.jpg', NULL, 0, 1, @AdminId);
END
GO

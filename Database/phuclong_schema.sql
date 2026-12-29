-- Schema-only bootstrap script for the PHUCLONG application.
-- Generated from the JPA entities in SourceCode/phuclong/src/main/java/com/phuclong/entity.
-- This script does not export or insert existing application data.

IF DB_ID(N'PHUCLONG') IS NULL
    CREATE DATABASE [PHUCLONG];
GO

USE [PHUCLONG];
GO

IF OBJECT_ID(N'dbo.roles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.roles (
        role_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_roles PRIMARY KEY,
        role_name NVARCHAR(255) NOT NULL,
        description NVARCHAR(255) NULL,
        CONSTRAINT UQ_roles_role_name UNIQUE (role_name)
    );
END;
GO

IF OBJECT_ID(N'dbo.categories', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.categories (
        category_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_categories PRIMARY KEY,
        category_name NVARCHAR(255) NOT NULL,
        description NVARCHAR(255) NULL,
        is_active BIT NOT NULL,
        created_at DATETIME2(6) NOT NULL,
        CONSTRAINT UQ_categories_category_name UNIQUE (category_name)
    );
END;
GO

IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        user_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_users PRIMARY KEY,
        role_id INT NOT NULL,
        username NVARCHAR(255) NOT NULL,
        password NVARCHAR(255) NOT NULL,
        full_name NVARCHAR(150) NOT NULL,
        email NVARCHAR(255) NULL,
        phone NVARCHAR(255) NULL,
        is_active BIT NOT NULL,
        created_at DATETIME2(6) NOT NULL,
        CONSTRAINT UQ_users_username UNIQUE (username),
        CONSTRAINT UQ_users_email UNIQUE (email),
        CONSTRAINT FK_users_roles FOREIGN KEY (role_id) REFERENCES dbo.roles(role_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.products', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.products (
        product_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_products PRIMARY KEY,
        category_id INT NOT NULL,
        product_name NVARCHAR(150) NOT NULL,
        description NVARCHAR(500) NULL,
        price DECIMAL(12,2) NOT NULL,
        image_url NVARCHAR(500) NULL,
        is_available BIT NOT NULL,
        created_at DATETIME2(6) NOT NULL,
        CONSTRAINT FK_products_categories FOREIGN KEY (category_id) REFERENCES dbo.categories(category_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.employees', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.employees (
        employee_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_employees PRIMARY KEY,
        user_id INT NOT NULL,
        employee_code NVARCHAR(20) NOT NULL,
        position NVARCHAR(50) NOT NULL,
        hire_date DATE NULL,
        salary DECIMAL(12,2) NULL,
        is_working BIT NOT NULL,
        CONSTRAINT UQ_employees_user_id UNIQUE (user_id),
        CONSTRAINT UQ_employees_employee_code UNIQUE (employee_code),
        CONSTRAINT FK_employees_users FOREIGN KEY (user_id) REFERENCES dbo.users(user_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.orders', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders (
        order_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_orders PRIMARY KEY,
        user_id INT NOT NULL,
        order_date DATETIME2(6) NOT NULL,
        total_amount DECIMAL(12,2) NOT NULL,
        order_type NVARCHAR(20) NOT NULL,
        order_status NVARCHAR(30) NOT NULL,
        delivery_address NVARCHAR(500) NULL,
        note NVARCHAR(500) NULL,
        created_at DATETIME2(6) NOT NULL,
        CONSTRAINT FK_orders_users FOREIGN KEY (user_id) REFERENCES dbo.users(user_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.order_details', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_details (
        order_detail_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_order_details PRIMARY KEY,
        order_id INT NOT NULL,
        product_id INT NOT NULL,
        quantity INT NOT NULL,
        unit_price DECIMAL(12,2) NOT NULL,
        subtotal DECIMAL(12,2) NOT NULL,
        size NVARCHAR(20) NULL,
        sugar_level INT NULL,
        ice_level INT NULL,
        CONSTRAINT FK_order_details_orders FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id),
        CONSTRAINT FK_order_details_products FOREIGN KEY (product_id) REFERENCES dbo.products(product_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.payments', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.payments (
        payment_id INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_payments PRIMARY KEY,
        order_id INT NOT NULL,
        payment_method NVARCHAR(30) NOT NULL,
        payment_amount DECIMAL(12,2) NOT NULL,
        payment_status NVARCHAR(30) NOT NULL,
        transaction_code NVARCHAR(100) NULL,
        paid_at DATETIME2(6) NULL,
        created_at DATETIME2(6) NOT NULL,
        CONSTRAINT FK_payments_orders FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id)
    );
END;
GO

-- =====================================================
-- RKTech Product Management Database DDL
-- PostgreSQL Database Schema
-- =====================================================

-- Create Database (if needed)
-- CREATE DATABASE rktech_db;
-- \c rktech_db;

-- =====================================================
-- Create Enum Types
-- =====================================================

-- Product Category Enum
CREATE TYPE product_category_enum AS ENUM (
    'ELECTRONICS',
    'CLOTHING', 
    'FOOD',
    'BOOKS',
    'HOME',
    'SPORTS',
    'TOYS',
    'HEALTH',
    'BEAUTY',
    'AUTOMOTIVE',
    'OTHER'
);

-- =====================================================
-- Create Tables
-- =====================================================

-- Products Table
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10,2) NOT NULL CHECK (price > 0),
    stock_quantity INTEGER NOT NULL CHECK (stock_quantity >= 0),
    category product_category_enum NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

-- =====================================================
-- Create Indexes for Performance
-- =====================================================

-- Index for SKU lookups (unique constraint already provides index)
-- CREATE UNIQUE INDEX idx_products_sku ON products(sku);

-- Index for category filtering
CREATE INDEX idx_products_category ON products(category);

-- Index for active status filtering
CREATE INDEX idx_products_active ON products(is_active);

-- Composite index for active products by category
CREATE INDEX idx_products_active_category ON products(is_active, category);

-- Index for stock quantity queries (low stock alerts)
CREATE INDEX idx_products_stock_quantity ON products(stock_quantity) WHERE stock_quantity < 10;

-- Index for name searches (partial matches)
CREATE INDEX idx_products_name ON products USING gin(to_tsvector('english', name));

-- Index for created_at timestamp
CREATE INDEX idx_products_created_at ON products(created_at);

-- =====================================================
-- Create Triggers for Automatic Timestamp Updates
-- =====================================================

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger to automatically update updated_at on row updates
CREATE TRIGGER update_products_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- Create Views for Common Queries
-- =====================================================

-- View for active products only
CREATE VIEW active_products AS
SELECT 
    id,
    sku,
    name,
    description,
    price,
    stock_quantity,
    category,
    created_at,
    updated_at
FROM products 
WHERE is_active = true;

-- View for low stock products
CREATE VIEW low_stock_products AS
SELECT 
    id,
    sku,
    name,
    description,
    price,
    stock_quantity,
    category,
    created_at,
    updated_at
FROM products 
WHERE is_active = true AND stock_quantity < 10;

-- View for products by category summary
CREATE VIEW product_category_summary AS
SELECT 
    category,
    COUNT(*) as total_products,
    COUNT(*) FILTER (WHERE is_active = true) as active_products,
    SUM(stock_quantity) as total_stock,
    AVG(price) as average_price,
    MIN(price) as min_price,
    MAX(price) as max_price
FROM products
GROUP BY category;

-- =====================================================
-- Create Sequences (if needed for manual ID management)
-- =====================================================

-- Sequence for product IDs (handled by BIGSERIAL, but included for reference)
-- CREATE SEQUENCE IF NOT EXISTS products_id_seq
--     START WITH 1
--     INCREMENT BY 1
--     NO MINVALUE
--     NO MAXVALUE
--     CACHE 1;

-- =====================================================
-- Insert Sample Data (Optional)
-- =====================================================

-- Sample Electronics Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('ELEC-001', 'Smartphone X1', 'Latest flagship smartphone with 5G', 699.99, 50, 'ELECTRONICS', true),
('ELEC-002', 'Laptop Pro 15', 'High-performance laptop for professionals', 1299.99, 25, 'ELECTRONICS', true),
('ELEC-003', 'Wireless Headphones', 'Noise-cancelling Bluetooth headphones', 199.99, 100, 'ELECTRONICS', true),
('ELEC-004', 'Smart Watch', 'Fitness and health tracking smartwatch', 299.99, 75, 'ELECTRONICS', true),
('ELEC-005', 'Tablet 10"', 'Portable tablet for work and entertainment', 449.99, 30, 'ELECTRONICS', true);

-- Sample Clothing Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('CLOTH-001', 'Men T-Shirt', 'Cotton t-shirt, various colors', 19.99, 200, 'CLOTHING', true),
('CLOTH-002', 'Women Jeans', 'Classic fit denim jeans', 49.99, 150, 'CLOTHING', true),
('CLOTH-003', 'Sports Jacket', 'Waterproof sports jacket', 89.99, 80, 'CLOTHING', true),
('CLOTH-004', 'Formal Shirt', 'Business formal cotton shirt', 39.99, 120, 'CLOTHING', true),
('CLOTH-005', 'Running Shoes', 'Athletic running shoes', 79.99, 90, 'CLOTHING', true);

-- Sample Food Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('FOOD-001', 'Organic Coffee', 'Premium organic coffee beans', 24.99, 60, 'FOOD', true),
('FOOD-002', 'Green Tea Set', 'Assorted green tea collection', 15.99, 100, 'FOOD', true),
('FOOD-003', 'Dark Chocolate', '70% cocoa dark chocolate', 8.99, 200, 'FOOD', true),
('FOOD-004', 'Honey Jar', 'Pure natural honey', 12.99, 80, 'FOOD', true),
('FOOD-005', 'Protein Bars', 'High protein energy bars', 29.99, 150, 'FOOD', true);

-- Sample Books Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('BOOK-001', 'Java Programming', 'Complete guide to Java development', 45.99, 40, 'BOOKS', true),
('BOOK-002', 'Design Patterns', 'Software design patterns reference', 39.99, 35, 'BOOKS', true),
('BOOK-003', 'Data Structures', 'Algorithms and data structures', 52.99, 30, 'BOOKS', true),
('BOOK-004', 'Web Development', 'Modern web development guide', 41.99, 45, 'BOOKS', true),
('BOOK-005', 'Database Design', 'Database design and optimization', 48.99, 25, 'BOOKS', true);

-- Sample Home Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('HOME-001', 'Coffee Maker', 'Automatic drip coffee maker', 89.99, 60, 'HOME', true),
('HOME-002', 'Desk Lamp', 'LED desk lamp with adjustable brightness', 34.99, 80, 'HOME', true),
('HOME-003', 'Throw Pillows', 'Decorative throw pillows set', 24.99, 120, 'HOME', true),
('HOME-004', 'Kitchen Scale', 'Digital kitchen scale', 19.99, 90, 'HOME', true),
('HOME-005', 'Wall Clock', 'Modern decorative wall clock', 29.99, 70, 'HOME', true);

-- Sample Sports Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('SPORT-001', 'Yoga Mat', 'Non-slip exercise yoga mat', 29.99, 100, 'SPORTS', true),
('SPORT-002', 'Dumbbells Set', 'Adjustable dumbbells set', 149.99, 40, 'SPORTS', true),
('SPORT-003', 'Running Belt', 'Adjustable running waist belt', 19.99, 150, 'SPORTS', true),
('SPORT-004', 'Jump Rope', 'Speed jump rope for cardio', 12.99, 200, 'SPORTS', true),
('SPORT-005', 'Water Bottle', 'Insulated sports water bottle', 24.99, 180, 'SPORTS', true);

-- Sample Toys Products
INSERT INTO products (sku, name, description, price, stock_quantity, category, is_active) VALUES
('TOY-001', 'Building Blocks', 'Educational building blocks set', 34.99, 80, 'TOYS', true),
('TOY-002', 'Board Game', 'Family strategy board game', 29.99, 60, 'TOYS', true),
('TOY-003', 'Puzzle Set', '1000-piece jigsaw puzzle', 19.99, 100, 'TOYS', true),
('TOY-004', 'Art Kit', 'Children art and craft kit', 24.99, 70, 'TOYS', true),
('TOY-005', 'RC Car', 'Remote control toy car', 49.99, 50, 'TOYS', true);

-- =====================================================
-- Create Stored Procedures (Optional)
-- =====================================================

-- Procedure to get products by category with stock info
CREATE OR REPLACE FUNCTION get_products_by_category_with_stock(
    p_category product_category_enum,
    p_min_stock INTEGER DEFAULT 0
)
RETURNS TABLE (
    product_id BIGINT,
    product_sku VARCHAR(100),
    product_name VARCHAR(200),
    product_price DECIMAL(10,2),
    stock_level INTEGER,
    stock_status VARCHAR(20)
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        p.id,
        p.sku,
        p.name,
        p.price,
        p.stock_quantity,
        CASE 
            WHEN p.stock_quantity = 0 THEN 'OUT_OF_STOCK'
            WHEN p.stock_quantity < p_min_stock THEN 'LOW_STOCK'
            ELSE 'IN_STOCK'
        END as stock_status
    FROM products p
    WHERE p.category = p_category AND p.is_active = true
    ORDER BY p.name;
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- Create Functions for Common Operations
-- =====================================================

-- Function to calculate total inventory value
CREATE OR REPLACE FUNCTION calculate_total_inventory_value()
RETURNS DECIMAL(15,2) AS $$
DECLARE
    total_value DECIMAL(15,2);
BEGIN
    SELECT SUM(price * stock_quantity)
    INTO total_value
    FROM products
    WHERE is_active = true;
    
    RETURN COALESCE(total_value, 0);
END;
$$ LANGUAGE plpgsql;

-- Function to get top selling categories (by stock quantity)
CREATE OR REPLACE FUNCTION get_top_categories_by_stock(
    p_limit INTEGER DEFAULT 5
)
RETURNS TABLE (
    category product_category_enum,
    total_stock INTEGER,
    product_count INTEGER
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        p.category,
        SUM(p.stock_quantity) as total_stock,
        COUNT(*) as product_count
    FROM products p
    WHERE p.is_active = true
    GROUP BY p.category
    ORDER BY total_stock DESC
    LIMIT p_limit;
END;
$$ LANGUAGE plpgsql;

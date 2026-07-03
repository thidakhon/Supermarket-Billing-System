-- ============================================================
-- Supermarket Billing System - Database Schema (PostgreSQL)
-- ============================================================
-- Run this once against a fresh database, e.g.:
--   createdb supermarket_db
--   psql -d supermarket_db -f sql/schema.sql
-- ============================================================

DROP TABLE IF EXISTS bill_items CASCADE;
DROP TABLE IF EXISTS bills CASCADE;
DROP TABLE IF EXISTS products CASCADE;

-- Products table -------------------------------------------------
CREATE TABLE products (
    product_id   VARCHAR(20) PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    price        NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    qty          INTEGER NOT NULL CHECK (qty >= 0),
    image_path   VARCHAR(500),               -- local path to the product image
    low_stock_threshold INTEGER NOT NULL DEFAULT 10
);

-- Bills table (one row per completed sale / transaction) --------
CREATE TABLE bills (
    bill_id      SERIAL PRIMARY KEY,
    employee_name VARCHAR(100),
    bill_date    TIMESTAMP NOT NULL DEFAULT NOW(),
    grand_total  NUMERIC(10,2) NOT NULL DEFAULT 0
);

-- Bill items table (line items belonging to a bill) --------------
CREATE TABLE bill_items (
    id           SERIAL PRIMARY KEY,
    bill_id      INTEGER NOT NULL REFERENCES bills(bill_id) ON DELETE CASCADE,
    product_id   VARCHAR(20) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    price        NUMERIC(10,2) NOT NULL,
    qty          INTEGER NOT NULL,
    total        NUMERIC(10,2) NOT NULL
);

-- Sample seed data (matches the Figma mock data) ------------------
INSERT INTO products (product_id, name, price, qty, image_path) VALUES
('B200', 'Banana',        2.00, 50, NULL),
('B201', 'Sunflower Oil', 2.00, 50, NULL),
('B202', 'Rice',         12.00, 50, NULL),
('B203', 'Sugar',         1.30, 50, NULL),
('B204', 'Milk',          1.20, 50, NULL),
('B205', 'Salt',          0.50, 50, NULL),
('B206', 'Eggs',          2.40, 50, NULL),
('B207', 'Tea',           2.80, 50, NULL);

CREATE INDEX idx_bill_items_bill_id ON bill_items(bill_id);
CREATE INDEX idx_bill_items_product_id ON bill_items(product_id);

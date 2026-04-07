-- H2 Database Schema for Phone Accessories Management System

-- Brands Table
CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    website_url VARCHAR(255),
    contact_email VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Categories Table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Accessories Table
CREATE TABLE accessories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    description TEXT,
    type VARCHAR(100),
    color VARCHAR(50),
    material VARCHAR(100),
    weight_grams DECIMAL(8,2),
    image_url VARCHAR(500),
    sku VARCHAR(100) UNIQUE,
    brand_id BIGINT,
    category_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (brand_id) REFERENCES brands(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Indexes for performance
CREATE INDEX idx_accessories_brand_id ON accessories(brand_id);
CREATE INDEX idx_accessories_category_id ON accessories(category_id);
CREATE INDEX idx_accessories_name ON accessories(name);
CREATE INDEX idx_accessories_price ON accessories(price);
CREATE INDEX idx_accessories_stock ON accessories(stock);
CREATE INDEX idx_accessories_sku ON accessories(sku);
CREATE INDEX idx_accessories_type ON accessories(type);

-- Sample Data
INSERT INTO brands (name, description, website_url, contact_email) VALUES
('Apple', 'Premium technology company', 'https://www.apple.com', 'support@apple.com'),
('Samsung', 'Global technology leader', 'https://www.samsung.com', 'support@samsung.com'),
('Xiaomi', 'Affordable innovation', 'https://www.mi.com', 'support@mi.com'),
('Anker', 'Charging solutions', 'https://www.anker.com', 'support@anker.com');

INSERT INTO categories (name, description) VALUES
('Chargers & Cables', 'Power accessories and cables'),
('Cases & Protection', 'Phone cases and screen protectors'),
('Audio', 'Headphones, earbuds, and speakers'),
('Mounts & Stands', 'Car mounts and phone stands'),
('Power Banks', 'Portable power solutions');

INSERT INTO accessories (name, price, stock, description, type, color, material, weight_grams, sku, brand_id, category_id) VALUES
('iPhone 15 Pro Case', 29.99, 50, 'Premium silicone case for iPhone 15 Pro', 'Phone Case', 'Black', 'Silicone', 25.5, 'IP15P-001', 1, 2),
('Samsung Galaxy S24 Charger', 39.99, 30, 'Fast wall charger for Galaxy S24', 'Wall Charger', 'White', 'Plastic', 45.0, 'SGS24-001', 2, 1),
('AirPods Pro 2', 249.99, 25, 'Wireless earbuds with active noise cancellation', 'Earbuds', 'White', 'Plastic', 55.8, 'APP2-001', 1, 3),
('Xiaomi Power Bank 20000mAh', 49.99, 40, 'High-capacity portable charger', 'Power Bank', 'Black', 'Plastic', 434.0, 'XIA-PB-001', 3, 5),
('Anker Car Mount', 24.99, 60, 'Adjustable car phone mount', 'Car Mount', 'Silver', 'Metal', 125.0, 'ANK-CM-001', 4, 4);

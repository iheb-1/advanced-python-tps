-- Sample data for H2 database (compatible with JPA)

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

INSERT INTO accessories (name, price, stock, description, accessory_type, color, material, weight_grams, sku, brand_id, category_id) VALUES
('iPhone 15 Pro Case', 29.99, 50, 'Premium silicone case for iPhone 15 Pro', 'Phone Case', 'Black', 'Silicone', 25.5, 'IP15P-001', 1, 2),
('Samsung Galaxy S24 Charger', 39.99, 30, 'Fast wall charger for Galaxy S24', 'Wall Charger', 'White', 'Plastic', 45.0, 'SGS24-001', 2, 1),
('AirPods Pro 2', 249.99, 25, 'Wireless earbuds with active noise cancellation', 'Earbuds', 'White', 'Plastic', 55.8, 'APP2-001', 1, 3),
('Xiaomi Power Bank 20000mAh', 49.99, 40, 'High-capacity portable charger', 'Power Bank', 'Black', 'Plastic', 434.0, 'XIA-PB-001', 3, 5),
('Anker Car Mount', 24.99, 60, 'Adjustable car phone mount', 'Car Mount', 'Silver', 'Metal', 125.0, 'ANK-CM-001', 4, 4);

-- Seed Order Items: Line items for each order (snapshot pricing)
INSERT INTO order_items (order_id, product_id, provider_id, product_name, product_sku, quantity, unit_price, total_price) VALUES
-- Order 1: Dell XPS 15
(1, 1, 1, 'Dell XPS 15 Laptop', 'DELL-XPS15-001', 1, 1299.99, 1299.99),

-- Order 2: Nike shoes + Levis jeans
(2, 5, 2, 'Nike Air Max 270 Women', 'NIKE-AM270W-8', 1, 149.99, 149.99),
(2, 4, 2, 'Levi''s 501 Original Jeans', 'LEVI-501-32X34', 1, 69.99, 69.99),

-- Order 3: Ergonomic chair + L-shaped desk
(3, 8, 3, 'Ergonomic Office Chair', 'HG-ERGOCHAIR-BLK', 1, 249.99, 249.99),
(3, 7, 3, 'Modern L-Shaped Desk', 'HG-LDESK-BLK', 1, 329.99, 329.99),

-- Order 4: Sony headphones
(4, 3, 1, 'Sony WH-1000XM5 Headphones', 'SONY-WH1000XM5', 1, 399.99, 399.99),

-- Order 5: Modern desk (cancelled)
(5, 7, 3, 'Modern L-Shaped Desk', 'HG-LDESK-BLK', 1, 329.99, 329.99),

-- Order 6: iPhone 14 Pro Max
(6, 2, 1, 'iPhone 14 Pro Max', 'APPL-IP14PM-256', 1, 1099.99, 1099.99),

-- Order 7: Smart bulb 4-pack
(7, 9, 3, 'LED Smart Bulb 4-Pack', 'HG-SMARTBULB-4PK', 1, 49.99, 49.99),

-- Order 8: Adjustable dumbbell set
(8, 10, 1, 'Adjustable Dumbbell Set', 'TG-DUMBELL-SET', 1, 299.99, 299.99),

-- Order 9: Nike shoes
(9, 5, 2, 'Nike Air Max 270 Women', 'NIKE-AM270W-8', 1, 149.99, 149.99),

-- Order 10: Ergonomic chair
(10, 8, 3, 'Ergonomic Office Chair', 'HG-ERGOCHAIR-BLK', 1, 249.99, 249.99);

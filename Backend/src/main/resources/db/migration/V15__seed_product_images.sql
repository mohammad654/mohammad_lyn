-- Seed Product Images: 10 primary images (1 per product)
-- Note: Using placeholder image URLs - replace with actual CDN/storage URLs in production
INSERT INTO product_images (product_id, image_url, alt_text, display_order, is_primary) VALUES
(1, '/images/products/dell-xps-15-main.jpg', 'Dell XPS 15 Laptop Front View', 1, TRUE),
(2, '/images/products/iphone-14-pro-max-main.jpg', 'iPhone 14 Pro Max in Deep Purple', 1, TRUE),
(3, '/images/products/sony-wh1000xm5-main.jpg', 'Sony WH-1000XM5 Headphones', 1, TRUE),
(4, '/images/products/levis-501-main.jpg', 'Levi''s 501 Original Jeans Indigo', 1, TRUE),
(5, '/images/products/nike-air-max-270-main.jpg', 'Nike Air Max 270 Women''s Shoes', 1, TRUE),
(6, '/images/products/zara-floral-dress-main.jpg', 'Zara Floral Summer Dress', 1, TRUE),
(7, '/images/products/l-shaped-desk-main.jpg', 'Modern L-Shaped Desk Setup', 1, TRUE),
(8, '/images/products/ergonomic-chair-main.jpg', 'Ergonomic Office Chair Black', 1, TRUE),
(9, '/images/products/smart-bulb-4pack-main.jpg', 'LED Smart Bulb 4-Pack', 1, TRUE),
(10, '/images/products/adjustable-dumbbell-main.jpg', 'Adjustable Dumbbell Set', 1, TRUE);

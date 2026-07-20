-- Seed Categories: 10 categories with parent-child hierarchy
INSERT INTO categories (name, slug, description, parent_id, display_order, is_active) VALUES
('Electronics', 'electronics', 'Electronic devices and accessories', NULL, 1, TRUE),
('Fashion', 'fashion', 'Clothing, shoes, and accessories', NULL, 2, TRUE),
('Home & Living', 'home-living', 'Furniture, decor, and household items', NULL, 3, TRUE),
('Sports & Outdoors', 'sports-outdoors', 'Sports equipment and outdoor gear', NULL, 4, TRUE),
('Laptops', 'laptops', 'Notebooks and portable computers', 1, 1, TRUE),
('Smartphones', 'smartphones', 'Mobile phones and accessories', 1, 2, TRUE),
('Mens Clothing', 'mens-clothing', 'Apparel for men', 2, 1, TRUE),
('Womens Clothing', 'womens-clothing', 'Apparel for women', 2, 2, TRUE),
('Furniture', 'furniture', 'Home and office furniture', 3, 1, TRUE),
('Fitness Equipment', 'fitness-equipment', 'Workout and training gear', 4, 1, TRUE);

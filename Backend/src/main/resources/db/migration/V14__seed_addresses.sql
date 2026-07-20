-- Seed Addresses: 10 addresses for customers (2 per active customer)
INSERT INTO addresses (user_id, address_type, full_name, phone, address_line1, address_line2, city, state_province, postal_code, country, is_default) VALUES
(6, 'SHIPPING', 'Emily Davis', '+1-555-0201', '742 Evergreen Terrace', 'Apt 4B', 'Springfield', 'Illinois', '62701', 'USA', TRUE),
(6, 'BILLING', 'Emily Davis', '+1-555-0201', '742 Evergreen Terrace', 'Apt 4B', 'Springfield', 'Illinois', '62701', 'USA', FALSE),
(7, 'SHIPPING', 'James Wilson', '+1-555-0202', '1313 Mockingbird Lane', NULL, 'Austin', 'Texas', '73301', 'USA', TRUE),
(7, 'BILLING', 'James Wilson', '+1-555-0202', '500 Commerce Street', 'Suite 200', 'Austin', 'Texas', '73301', 'USA', FALSE),
(8, 'SHIPPING', 'Maria Garcia', '+1-555-0203', '221B Baker Street', NULL, 'Seattle', 'Washington', '98101', 'USA', TRUE),
(8, 'SHIPPING', 'Maria Garcia', '+1-555-0203', '456 Holiday Drive', NULL, 'Portland', 'Oregon', '97201', 'USA', FALSE),
(9, 'SHIPPING', 'David Martinez', '+1-555-0204', '90210 Rodeo Drive', NULL, 'Beverly Hills', 'California', '90210', 'USA', TRUE),
(9, 'BILLING', 'David Martinez', '+1-555-0204', '90210 Rodeo Drive', NULL, 'Beverly Hills', 'California', '90210', 'USA', FALSE),
(10, 'SHIPPING', 'Lisa Anderson', '+1-555-0205', '1600 Pennsylvania Avenue', NULL, 'Washington', 'District of Columbia', '20500', 'USA', TRUE),
(10, 'BILLING', 'Lisa Anderson', '+1-555-0205', '1600 Pennsylvania Avenue', NULL, 'Washington', 'District of Columbia', '20500', 'USA', FALSE);

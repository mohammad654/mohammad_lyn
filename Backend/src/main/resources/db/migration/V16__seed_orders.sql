-- Seed Orders: 10 orders with varied statuses and payment states
INSERT INTO orders (user_id, order_number, order_status, payment_status, payment_method, subtotal, tax_amount, shipping_cost, discount_amount, total_amount, shipping_address_id, billing_address_id, notes, cancelled_at, shipped_at, delivered_at, created_at) VALUES
(6, 'ORD-2024-000001', 'DELIVERED', 'PAID', 'Credit Card', 1299.99, 104.00, 0.00, 0.00, 1403.99, 1, 2, NULL, NULL, '2024-01-15 10:30:00', '2024-01-20 14:25:00', '2024-01-10 09:15:00'),
(7, 'ORD-2024-000002', 'SHIPPED', 'PAID', 'PayPal', 219.98, 17.60, 12.99, 0.00, 250.57, 3, 4, 'Leave at front door', NULL, '2024-01-18 08:45:00', NULL, '2024-01-16 14:20:00'),
(8, 'ORD-2024-000003', 'PROCESSING', 'PAID', 'Credit Card', 579.98, 46.40, 0.00, 50.00, 576.38, 5, 5, NULL, NULL, NULL, NULL, '2024-01-17 11:30:00'),
(6, 'ORD-2024-000004', 'DELIVERED', 'PAID', 'Debit Card', 399.99, 32.00, 9.99, 0.00, 441.98, 1, 2, NULL, NULL, '2024-01-12 15:20:00', '2024-01-16 10:15:00', '2024-01-11 16:45:00'),
(9, 'ORD-2024-000005', 'CANCELLED', 'REFUNDED', 'Credit Card', 329.99, 26.40, 19.99, 0.00, 376.38, 7, 8, 'Customer changed mind', '2024-01-14 09:30:00', NULL, NULL, '2024-01-13 13:10:00'),
(7, 'ORD-2024-000006', 'DELIVERED', 'PAID', 'PayPal', 1099.99, 88.00, 0.00, 0.00, 1187.99, 3, 4, NULL, NULL, '2024-01-08 11:25:00', '2024-01-12 16:40:00', '2024-01-05 10:20:00'),
(8, 'ORD-2024-000007', 'CONFIRMED', 'PAID', 'Credit Card', 49.99, 4.00, 5.99, 0.00, 59.98, 6, 5, NULL, NULL, NULL, NULL, '2024-01-19 08:55:00'),
(9, 'ORD-2024-000008', 'PENDING', 'PENDING', NULL, 299.99, 24.00, 14.99, 0.00, 338.98, 7, 8, NULL, NULL, NULL, NULL, '2024-01-20 15:30:00'),
(6, 'ORD-2024-000009', 'SHIPPED', 'PAID', 'Credit Card', 149.99, 12.00, 7.99, 0.00, 169.98, 1, 2, 'Gift wrap requested', NULL, '2024-01-19 14:10:00', NULL, '2024-01-18 09:40:00'),
(8, 'ORD-2024-000010', 'DELIVERED', 'PAID', 'Debit Card', 249.99, 20.00, 0.00, 25.00, 244.99, 5, 5, NULL, NULL, '2024-01-10 13:45:00', '2024-01-14 11:20:00', '2024-01-09 12:15:00');

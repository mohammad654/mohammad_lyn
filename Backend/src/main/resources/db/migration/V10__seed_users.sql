-- V10__seed_users.sql
DELETE FROM users;
ALTER TABLE users AUTO_INCREMENT = 1;

-- Password: Password123!
-- BCrypt hash generated with cost 12
INSERT INTO users (email, password_hash, first_name, last_name, phone, role, is_active, email_verified) VALUES
('john.doe@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'John', 'Doe', '+1234567890', 'USER', TRUE, TRUE),
('jane.smith@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Jane', 'Smith', '+1234567891', 'USER', TRUE, TRUE),
('admin@store.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Admin', 'User', '+1234567892', 'ADMIN', TRUE, TRUE),
('superadmin@store.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Super', 'Admin', '+1234567893', 'SUPER_ADMIN', TRUE, TRUE),
('provider1@store.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Provider', 'One', '+1234567894', 'PROVIDER', TRUE, TRUE),
('provider2@store.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Provider', 'Two', '+1234567895', 'PROVIDER', TRUE, TRUE),
('alice.wonder@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Alice', 'Wonder', '+1234567896', 'USER', TRUE, FALSE),
('bob.builder@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Bob', 'Builder', '+1234567897', 'USER', TRUE, TRUE),
('charlie.brown@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'Charlie', 'Brown', '+1234567898', 'USER', FALSE, TRUE),
('david.jones@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIq8m6K7bO', 'David', 'Jones', '+1234567899', 'USER', TRUE, TRUE);

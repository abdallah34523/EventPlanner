CREATE DATABASE IF NOT EXISTS eventplanner
CHARACTER SET utf8mb4;

USE eventplanner;

CREATE TABLE IF NOT EXISTS suppliers (
    supplierId INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    serviceType VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL
);

INSERT INTO suppliers
    (supplierId, name, serviceType, phone, email)
VALUES
    (1, 'Carmel Photography', 'Photography',
    '0500000001', 'photo@example.com'),

    (2, 'Sound Events', 'DJ',
    '0500000002', 'dj@example.com'),

    (3, 'Royal Palace', 'Event Hall',
    '0500000003', 'hall@example.com'),

    (4, 'Golden Catering', 'Catering',
    '0500000004', 'catering@example.com'),

    (5, 'Rose Flowers', 'Decoration',
    '0500000005', 'flowers@example.com'),

    (6, 'Sweet Moments', 'Desserts',
    '0500000006', 'desserts@example.com')
ON DUPLICATE KEY UPDATE supplierId = supplierId;

SELECT * FROM suppliers;
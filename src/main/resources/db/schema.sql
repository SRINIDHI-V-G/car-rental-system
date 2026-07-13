CREATE DATABASE IF NOT EXISTS car_rental;
USE car_rental;

CREATE TABLE IF NOT EXISTS customers (
    email VARCHAR(254) PRIMARY KEY,
    name VARCHAR(250) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(1000) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS admins (
    admin_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model VARCHAR(80) NOT NULL,
    brand VARCHAR(80) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    rate_per_day DECIMAL(10,2) NOT NULL,
    service_date DATE NOT NULL,
    CONSTRAINT chk_vehicle_rate CHECK (rate_per_day >= 0)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_email VARCHAR(254) NOT NULL,
    vehicle_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_cost DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_email) REFERENCES customers(email) ON DELETE RESTRICT,
    CONSTRAINT fk_booking_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE RESTRICT,
    CONSTRAINT chk_booking_dates CHECK (end_date > start_date),
    CONSTRAINT chk_booking_cost CHECK (total_cost >= 0)
);

CREATE TABLE IF NOT EXISTS complaints (
    complaint_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_email VARCHAR(254) NOT NULL,
    vehicle_id BIGINT NOT NULL,
    complaint TEXT NOT NULL,
    filed_on DATE NOT NULL,
    CONSTRAINT fk_complaint_customer FOREIGN KEY (customer_email) REFERENCES customers(email) ON DELETE CASCADE,
    CONSTRAINT fk_complaint_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS offers (
    offer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    offer_details VARCHAR(255) NOT NULL,
    discount_rate DECIMAL(5,2) NOT NULL,
    applicable_days VARCHAR(50) NOT NULL,
    CONSTRAINT chk_discount_rate CHECK (discount_rate BETWEEN 0 AND 100)
);

CREATE INDEX idx_bookings_customer ON bookings(customer_email);
CREATE INDEX idx_bookings_end_date ON bookings(end_date);

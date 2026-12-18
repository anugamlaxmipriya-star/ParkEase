-- =============================================================================
-- ParkEase - Intelligent Parking Space Booking and Management (India)
-- MySQL Database Schema Script
-- =============================================================================

CREATE DATABASE IF NOT EXISTS parkease_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE parkease_db;

-- -----------------------------------------------------------------------------
-- 1. Users Table
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. Parking Locations Table (Indian State / District / Area / INR Pricing)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS parking_locations (
    location_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_name VARCHAR(150) NOT NULL,
    country VARCHAR(60) NOT NULL DEFAULT 'India',
    state VARCHAR(80) NOT NULL DEFAULT 'Telangana',
    district VARCHAR(80) NOT NULL DEFAULT 'Hyderabad',
    city VARCHAR(80) NOT NULL DEFAULT 'Hyderabad',
    area VARCHAR(100) NOT NULL DEFAULT '',
    landmark VARCHAR(150) NULL,
    pincode VARCHAR(10) NULL,
    address VARCHAR(255) NOT NULL,
    total_slots INT NOT NULL DEFAULT 0,
    price_per_hour DECIMAL(10, 2) NOT NULL,
    description VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_locations_state_district (state, district)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 3. Parking Slots Table
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_id BIGINT NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    slot_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT fk_slots_location
        FOREIGN KEY (location_id) REFERENCES parking_locations(location_id)
        ON DELETE CASCADE,
    CONSTRAINT uk_location_slot_number UNIQUE (location_id, slot_number)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 4. Bookings Table
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    booking_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    entry_time TIME NOT NULL,
    exit_time TIME NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_bookings_code UNIQUE (booking_code),
    CONSTRAINT fk_bookings_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_bookings_slot
        FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)
        ON DELETE CASCADE,
    INDEX idx_bookings_slot_date (slot_id, booking_date, booking_status),
    INDEX idx_bookings_user (user_id, booking_date)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 5. Payments Table
-- payment_status also supports DEMO_SUCCESS for simulator-confirmed bookings.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL DEFAULT 'UPI',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PAID',
    payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    transaction_ref VARCHAR(64) NULL,
    payment_provider VARCHAR(30) NULL DEFAULT 'LEGACY_DEMO',
    CONSTRAINT uk_payments_booking UNIQUE (booking_id),
    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 6. Payment Orders (Razorpay and DEMO simulator pending checkout)
-- The order identifier stores Razorpay IDs or a `demo_`-prefixed simulator ID.
-- Successful payment flows create a confirmed booking and a payment record.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payment_orders (
    payment_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    razorpay_order_id VARCHAR(64) NOT NULL,
    idempotency_key VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    booking_id BIGINT NULL,
    booking_date DATE NOT NULL,
    entry_time TIME NOT NULL,
    exit_time TIME NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    preferred_payment_method VARCHAR(30) NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    razorpay_payment_id VARCHAR(64) NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payment_orders_razorpay_order UNIQUE (razorpay_order_id),
    CONSTRAINT uk_payment_orders_idempotency UNIQUE (idempotency_key),
    CONSTRAINT uk_payment_orders_razorpay_payment UNIQUE (razorpay_payment_id),
    CONSTRAINT uk_payment_orders_booking UNIQUE (booking_id),
    CONSTRAINT fk_payment_orders_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_payment_orders_slot
        FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_payment_orders_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
        ON DELETE SET NULL,
    INDEX idx_payment_orders_slot_window (slot_id, booking_date, order_status, expires_at)
) ENGINE=InnoDB;

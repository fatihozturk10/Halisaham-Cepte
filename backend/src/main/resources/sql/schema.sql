-- HALISAHA RESERVATION SYSTEM - COMPLETE DATABASE SCHEMA
-- This file contains all DDL (Data Definition Language) commands used in the project.
-- Generated for Documentation Purposes.

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(255),
    role VARCHAR(255) NOT NULL, -- 'USER', 'MANAGER'
    username VARCHAR(255) NOT NULL UNIQUE
);

-- 2. FACILITIES TABLE
CREATE TABLE IF NOT EXISTS facilities (
    id BIGSERIAL PRIMARY KEY,
    address VARCHAR(255) NOT NULL,
    features VARCHAR(255),
    image_url VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    price_per_hour DOUBLE PRECISION NOT NULL,
    rating DOUBLE PRECISION,
    review_count INTEGER,
    owner_id BIGINT,
    CONSTRAINT fk_facility_owner FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- 3. RESERVATIONS TABLE
CREATE TABLE IF NOT EXISTS reservations (
    id BIGSERIAL PRIMARY KEY,
    end_time TIME NOT NULL,
    reservation_date DATE NOT NULL,
    start_time TIME NOT NULL,
    status VARCHAR(255) NOT NULL, -- 'PENDING', 'CONFIRMED', 'CANCELLED'
    total_price DOUBLE PRECISION NOT NULL,
    facility_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_reservation_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 4. REVIEWS TABLE
CREATE TABLE IF NOT EXISTS reviews (
    id BIGSERIAL PRIMARY KEY,
    comment TEXT,
    created_at TIMESTAMP NOT NULL,
    rating INTEGER NOT NULL,
    facility_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_review_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 5. NOTIFICATIONS TABLE
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    created_at TIMESTAMP NOT NULL,
    is_read BOOLEAN,
    message VARCHAR(255) NOT NULL,
    type VARCHAR(255),
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 6. RESERVATION LOGS TABLE (AUDIT)
CREATE TABLE IF NOT EXISTS reservation_logs (
    id BIGSERIAL PRIMARY KEY,
    reservation_id BIGINT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_logs_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE
);

-- 7. USER LOGS TABLE (AUDIT)
CREATE TABLE IF NOT EXISTS user_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    field_changed VARCHAR(50),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- PROCEDURES AND TRIGGERS (ADVANCED DATABASE LOGIC)

-- PROCEDURE: Calculate Revenue
CREATE OR REPLACE FUNCTION calculate_facility_revenue(
    p_facility_id BIGINT,
    p_start_date DATE,
    p_end_date DATE
)
RETURNS DOUBLE PRECISION
LANGUAGE plpgsql
AS $$
DECLARE
    total_revenue DOUBLE PRECISION;
BEGIN
    SELECT COALESCE(SUM(total_price), 0)
    INTO total_revenue
    FROM reservations
    WHERE facility_id = p_facility_id
      AND reservation_date BETWEEN p_start_date AND p_end_date
      AND status = 'CONFIRMED';
    RETURN total_revenue;
END;
$$;

-- FUNCTION: Update Ratings
CREATE OR REPLACE FUNCTION update_facility_rating_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    target_facility_id BIGINT;
    new_avg_rating DOUBLE PRECISION;
    new_count INTEGER;
BEGIN
    IF (TG_OP = 'DELETE') THEN
        target_facility_id := OLD.facility_id;
    ELSE
        target_facility_id := NEW.facility_id;
    END IF;

    SELECT COALESCE(AVG(rating), 0), COUNT(*)
    INTO new_avg_rating, new_count
    FROM reviews
    WHERE facility_id = target_facility_id;

    UPDATE facilities
    SET rating = new_avg_rating,
        review_count = new_count
    WHERE id = target_facility_id;

    RETURN NULL;
END;
$$;

-- TRIGGER: Auto Update Rating
DROP TRIGGER IF EXISTS trg_update_rating ON reviews;
CREATE TRIGGER trg_update_rating
AFTER INSERT OR UPDATE OR DELETE
ON reviews
FOR EACH ROW
EXECUTE FUNCTION update_facility_rating_func();

-- FUNCTION: Log Reservation Changes
CREATE OR REPLACE FUNCTION log_reservation_changes_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF (OLD.status IS DISTINCT FROM NEW.status) THEN
        INSERT INTO reservation_logs (reservation_id, old_status, new_status, change_time)
        VALUES (NEW.id, OLD.status, NEW.status, NOW());
    END IF;
    RETURN NEW;
END;
$$;

-- TRIGGER: Log Reservation History
DROP TRIGGER IF EXISTS trg_log_reservation_changes ON reservations;
CREATE TRIGGER trg_log_reservation_changes
AFTER UPDATE
ON reservations
FOR EACH ROW
EXECUTE FUNCTION log_reservation_changes_func();

-- FUNCTION: Log User Profile Changes
CREATE OR REPLACE FUNCTION log_user_changes_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF (OLD.username IS DISTINCT FROM NEW.username) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'username', OLD.username, NEW.username, NOW());
    END IF;
    IF (OLD.email IS DISTINCT FROM NEW.email) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'email', OLD.email, NEW.email, NOW());
    END IF;
    IF (OLD.phone_number IS DISTINCT FROM NEW.phone_number) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'phone_number', OLD.phoneNumber, NEW.phoneNumber, NOW());
    END IF;
    RETURN NEW;
END;
$$;

-- TRIGGER: Log User History
DROP TRIGGER IF EXISTS trg_log_user_changes ON users;
CREATE TRIGGER trg_log_user_changes
AFTER UPDATE
ON users
FOR EACH ROW
EXECUTE FUNCTION log_user_changes_func();

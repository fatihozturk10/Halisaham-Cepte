-- STORED PROCEDURE: Calculate Revenue
-- Calculates the total revenue for a specific facility within a given date range.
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
      AND status = 'CONFIRMED'; -- Only count confirmed reservations
      
    RETURN total_revenue;
END;
$$;

###

-- TRIGGER FUNCTION: Update Facility Rating
-- Updates the average rating and review count in facilities table when specific events occur on reviews.
CREATE OR REPLACE FUNCTION update_facility_rating_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    target_facility_id BIGINT;
    new_avg_rating DOUBLE PRECISION;
    new_count INTEGER;
BEGIN
    -- Determine the facility_id based on the operation
    IF (TG_OP = 'DELETE') THEN
        target_facility_id := OLD.facility_id;
    ELSE
        target_facility_id := NEW.facility_id;
    END IF;

    -- Calculate new average and count
    SELECT COALESCE(AVG(rating), 0), COUNT(*)
    INTO new_avg_rating, new_count
    FROM reviews
    WHERE facility_id = target_facility_id;

    -- Update the facilities table
    UPDATE facilities
    SET rating = new_avg_rating,
        review_count = new_count
    WHERE id = target_facility_id;

    RETURN NULL; -- Return value is ignored for AFTER triggers
END;
$$;

###

-- TRIGGER DEFINITION
-- Binds the trigger function to the reviews table.
DROP TRIGGER IF EXISTS trg_update_rating ON reviews;

###

CREATE TRIGGER trg_update_rating
AFTER INSERT OR UPDATE OR DELETE
ON reviews
FOR EACH ROW
EXECUTE FUNCTION update_facility_rating_func();

###

-- TABLE: Reservation Logs
-- Stores history of reservation status changes.
CREATE TABLE IF NOT EXISTS reservation_logs (
    id SERIAL PRIMARY KEY,
    reservation_id BIGINT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_logs_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE
);

###

-- TRIGGER FUNCTION: Log Reservation Changes
-- Automatically inserts a log record when a reservation status changes.
CREATE OR REPLACE FUNCTION log_reservation_changes_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    -- Only log if status has changed
    IF (OLD.status IS DISTINCT FROM NEW.status) THEN
        INSERT INTO reservation_logs (reservation_id, old_status, new_status, change_time)
        VALUES (NEW.id, OLD.status, NEW.status, NOW());
    END IF;
    RETURN NEW;
END;
$$;

###

-- TRIGGER DEFINITION
-- Binds the logging trigger to the reservations table.
DROP TRIGGER IF EXISTS trg_log_reservation_changes ON reservations;

###

CREATE TRIGGER trg_log_reservation_changes
AFTER UPDATE
ON reservations
FOR EACH ROW
EXECUTE FUNCTION log_reservation_changes_func();

###

-- TABLE: User Logs
-- Stores history of user profile changes (username, email, phone).
CREATE TABLE IF NOT EXISTS user_logs (
    id SERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    field_changed VARCHAR(50),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

###

-- TRIGGER FUNCTION: Log User Profile Changes
-- Logs changes to username, email, and phone_number.
CREATE OR REPLACE FUNCTION log_user_changes_func()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    -- Check Username
    IF (OLD.username IS DISTINCT FROM NEW.username) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'username', OLD.username, NEW.username, NOW());
    END IF;

    -- Check Email
    IF (OLD.email IS DISTINCT FROM NEW.email) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'email', OLD.email, NEW.email, NOW());
    END IF;

    -- Check Phone Number
    IF (OLD.phone_number IS DISTINCT FROM NEW.phone_number) THEN
        INSERT INTO user_logs (user_id, field_changed, old_value, new_value, change_time)
        VALUES (NEW.id, 'phone_number', OLD.phone_number, NEW.phone_number, NOW());
    END IF;

    RETURN NEW;
END;
$$;

###

-- TRIGGER DEFINITION
-- Binds the user logging trigger to the users table.
DROP TRIGGER IF EXISTS trg_log_user_changes ON users;

###

CREATE TRIGGER trg_log_user_changes
AFTER UPDATE
ON users
FOR EACH ROW
EXECUTE FUNCTION log_user_changes_func();

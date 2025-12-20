-- Tabloları temizle (Geliştirme aşaması için)
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS facilities;
DROP TABLE IF EXISTS users;

-- Kullanıcılar Tablosu (Users)
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Şifreler hashlenmiş tutulmalı
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER', -- ADMIN veya USER
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sahalar Tablosu (Facilities)
CREATE TABLE facilities (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    price_per_hour DECIMAL(10, 2) NOT NULL,
    features TEXT, -- JSON veya virgülle ayrılmış özellikler (3NF için ayrı tablo olabilirdi ama basitlik için text)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Rezervasyonlar Tablosu (Reservations)
CREATE TABLE reservations (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id),
    facility_id INTEGER NOT NULL REFERENCES facilities(id),
    reservation_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL, -- Genelde start_time + 1 saat
    status VARCHAR(20) DEFAULT 'CONFIRMED', -- CONFIRMED, CANCELLED
    total_price DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Aynı saha aynı saatte iki kez rezerve edilemez (Basit Unique Constraint)
    -- Trigger ile daha kompleks kontrol yapılacak ama bu da bir güvenlik önlemidir.
    -- CONSTRAINT unique_reservation UNIQUE (facility_id, reservation_date, start_time) -- REMOVED due to inability to re-book cancelled slots
);

-- Indexler (Performans için)
CREATE INDEX idx_reservations_user ON reservations(user_id);
CREATE INDEX idx_reservations_facility ON reservations(facility_id);
CREATE INDEX idx_reservations_date ON reservations(reservation_date);

-- Örnek Kullanıcılar
INSERT INTO users (username, password, email, role) VALUES
('admin', '$2a$10$wS2/..hashed..password..', 'admin@halisaha.com', 'ADMIN'),
('ahmet', '$2a$10$wS2/..hashed..password..', 'ahmet@gmail.com', 'USER'),
('mehmet', '$2a$10$wS2/..hashed..password..', 'mehmet@gmail.com', 'USER');

-- Örnek Sahalar
INSERT INTO facilities (name, address, price_per_hour, features) VALUES
('Yıldız Halısaha', 'Kadıköy, İstanbul', 500.00, 'Duş, Otopark, Kafeterya'),
('Mega Center', 'Beşiktaş, İstanbul', 650.00, 'Kapalı Saha, Isıtma, Servis'),
('Güneş Spor Tesisleri', 'Üsküdar, İstanbul', 450.00, 'Açık Saha, Ayakkabı Kiralama');

-- Örnek Rezervasyonlar
-- Not: Tarihler geçmiş veya gelecek olabilir, test ederken dikkat edin.
INSERT INTO reservations (user_id, facility_id, reservation_date, start_time, end_time, status, total_price) VALUES
(2, 1, CURRENT_DATE, '19:00', '20:00', 'CONFIRMED', 500.00),
(3, 1, CURRENT_DATE + 1, '20:00', '21:00', 'CONFIRMED', 500.00),
(2, 2, CURRENT_DATE + 2, '21:00', '22:00', 'CONFIRMED', 650.00);

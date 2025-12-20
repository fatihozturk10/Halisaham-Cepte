-- Çifte Rezervasyon Kontrol Trigger Fonksiyonu
CREATE OR REPLACE FUNCTION check_double_booking()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    -- Eğer aynı saha, aynı tarih ve saatte, iptal edilmemiş başka bir rezervasyon varsa hata fırlat
    IF EXISTS (
        SELECT 1 
        FROM reservations 
        WHERE facility_id = NEW.facility_id 
          AND reservation_date = NEW.reservation_date 
          AND start_time = NEW.start_time
          AND status = 'CONFIRMED'
          AND id <> NEW.id -- Güncelleme durumunda kendi kendini engellememesi için
    ) THEN
        RAISE EXCEPTION 'Bu tarih ve saatte saha zaten rezerve edilmiş.';
    END IF;
    
    RETURN NEW;
END;
$$;

-- Trigger Tanımlama
DROP TRIGGER IF EXISTS trg_check_double_booking ON reservations;

CREATE TRIGGER trg_check_double_booking
BEFORE INSERT OR UPDATE ON reservations
FOR EACH ROW
EXECUTE FUNCTION check_double_booking();

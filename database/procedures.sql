-- Aylık Gelir Hesaplama Prosedürü
CREATE OR REPLACE FUNCTION calculate_monthly_revenue(
    p_month INTEGER,
    p_year INTEGER
)
RETURNS DECIMAL(10, 2)
LANGUAGE plpgsql
AS $$
DECLARE
    v_total_revenue DECIMAL(10, 2);
BEGIN
    SELECT COALESCE(SUM(total_price), 0)
    INTO v_total_revenue
    FROM reservations
    WHERE EXTRACT(MONTH FROM reservation_date) = p_month
      AND EXTRACT(YEAR FROM reservation_date) = p_year
      AND status = 'CONFIRMED';
      
    RETURN v_total_revenue;
END;
$$;

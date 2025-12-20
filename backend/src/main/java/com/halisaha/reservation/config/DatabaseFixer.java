package com.halisaha.reservation.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseFixer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseFixer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // Drop the simple unique constraint that prevents re-booking cancelled slots
            jdbcTemplate.execute("ALTER TABLE reservations DROP CONSTRAINT IF EXISTS unique_reservation");
            System.out.println("✅ Constraint 'unique_reservation' dropped successfully.");
        } catch (Exception e) {
            System.out.println("⚠️ Could not drop constraint (might not exist): " + e.getMessage());
        }
    }
}

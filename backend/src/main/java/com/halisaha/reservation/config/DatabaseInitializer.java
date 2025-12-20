package com.halisaha.reservation.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            Resource resource = new ClassPathResource("sql/triggers_procedures.sql");
            if (resource.exists()) {
                InputStreamReader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                String sqlScript = FileCopyUtils.copyToString(reader);

                // Split by custom delimiter "###"
                String[] statements = sqlScript.split("###");

                for (String statement : statements) {
                    if (statement.trim().isEmpty())
                        continue;
                    try {
                        jdbcTemplate.execute(statement.trim());
                    } catch (Exception e) {
                        System.err.println("Error executing statement: " + statement);
                        e.printStackTrace();
                    }
                }

                System.out.println("Database Triggers and Procedures initialized successfully.");
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize database objects: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
